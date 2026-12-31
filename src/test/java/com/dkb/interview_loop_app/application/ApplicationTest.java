package com.dkb.interview_loop_app.application;

import com.dkb.interview_loop_app.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicationTest {

    // 테스트마다 반복되는 객체 생성을 메서드로 뺌
    private Application createApplication() {
        return new Application(new User("me@example.com", "hash"), "테스트회사", "백엔드 개발자", ApplicationSource.WANTED,
                null, null, null, StageType.APPLIED, "서류 제출", null);
    }

    @Test
    @DisplayName("지원 내역을 만들면 결과는 IN_PROGRESS로 시작한다")
    void create_startsInProgress() {
        // when
        Application application = createApplication();

        // then
        assertThat(application.getResult()).isEqualTo(ApplicationResult.IN_PROGRESS);
    }

    @Test
    @DisplayName("진행 중이면 단계를 바꿀 수 있다")
    void changeStage_whenInProgress() {
        // given
        Application application = createApplication();

        application.changeStage(StageType.PRACTICAL_INTERVIEW, "1차 실무 면접");

        // then
        assertThat(application.getStageType()).isEqualTo(StageType.PRACTICAL_INTERVIEW);
        assertThat(application.getStageName()).isEqualTo("1차 실무 면접");
    }

    @Test
    @DisplayName("결과가 확정되면 단계를 바꿀 수 없다")
    void changeStage_whenResultFinalized_throwsException() {


        // given
        Application application = createApplication();


        application.changeResult(ApplicationResult.PASSED);

        // when & then
        assertThatThrownBy(() -> application.changeStage(StageType.OFFER, "처우 협의"))
                .isInstanceOf(IllegalStateException.class);
    }

}