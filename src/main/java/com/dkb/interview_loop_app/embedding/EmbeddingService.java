package com.dkb.interview_loop_app.embedding;

import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Service
public class EmbeddingService implements AutoCloseable {

    public static final int DIMENSION = 768;
    // 벡터를 만든 모델. 모델을 바꾸면 이 값이 다른 벡터를 다시 계산한다 (5단계 보충 작업)
    public static final String MODEL = "jhgan/ko-sroberta-multitask@8fca7c9-int8";

    private final OrtEnvironment env = OrtEnvironment.getEnvironment();
    private final OrtSession session;
    private final HuggingFaceTokenizer tokenizer;

    public EmbeddingService(EmbeddingProperties props) throws OrtException, IOException {
        Path dir = props.modelDir();
        Path model = dir.resolve("model.onnx");
        if (!Files.exists(model)) {
            throw new IllegalStateException("임베딩 모델이 없습니다: " + model.toAbsolutePath()
                    + " (docs/setup.md의 임베딩 모델 파일 참고)");
        }
        this.tokenizer = HuggingFaceTokenizer.builder()
                .optTokenizerPath(dir.resolve("tokenizer.json"))
                .optMaxLength(props.maxLength())
                .optTruncation(true)    // 128토큰보다 길면 자름
                .optPadding(false)      // 한 문장씩 넣으므로 패딩 불필요
                .build();
        this.session = env.createSession(model.toString());
    }

    /** 문장 하나 → 길이 1로 정규화된 768차원 벡터 */
    public float[] embed(String text) {
        Encoding enc = tokenizer.encode(text);
        long[] ids = enc.getIds();
        long[] mask = enc.getAttentionMask();
        try (OnnxTensor idsT = OnnxTensor.createTensor(env, new long[][]{ids});
             OnnxTensor maskT = OnnxTensor.createTensor(env, new long[][]{mask});
             OrtSession.Result result = session.run(Map.of("input_ids", idsT, "attention_mask", maskT))) {
            float[][] hidden = ((float[][][]) result.get(0).getValue())[0];  // [토큰 수][768]
            return normalize(meanPool(hidden, mask));
        } catch (OrtException e) {
            throw new IllegalStateException("임베딩 계산 실패", e);
        }
    }

    private static float[] meanPool(float[][] hidden, long[] mask) {
        float[] result = new float[hidden[0].length];   // 768칸, 처음엔 전부 0
        int count = 0;                                  // 더한 토큰 수

        for (int i = 0; i < hidden.length; i++) {       // 토큰 하나씩
            if (mask[i] == 1) {                         // 실제 단어 토큰만
                count++;
                for (int j = 0; j < result.length; j++) {   // 768개 숫자 하나씩
                    result[j] += hidden[i][j];
                }
            }
        }

        for (int j = 0; j < result.length; j++) {       // 합 → 평균
            result[j] /= count;
        }
        return result;
    }

    private static float[] normalize(float[] v) {
        double sum = 0;
        for (int j = 0; j < v.length; j++) {     // 모든 칸의 제곱을 더함
            sum += v[j] * v[j];
        }

        double norm = Math.sqrt(sum);             // 벡터의 길이

        for (int j = 0; j < v.length; j++) {     // 각 칸을 길이로 나눔 → 길이가 1이 됨
            v[j] /= (float) norm;
        }
        return v;
    }

    @Override
    public void close() throws OrtException {
        session.close();
        tokenizer.close();
    }
}