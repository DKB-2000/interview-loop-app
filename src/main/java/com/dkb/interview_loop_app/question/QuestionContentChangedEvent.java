package com.dkb.interview_loop_app.question;

// 질문이 새로 생겼거나 내용(content)이 바뀌었다는 알림. 받는 쪽이 id로 최신 내용을 다시 읽는다
public record QuestionContentChangedEvent(Long questionId) {
}
