package com.dkb.interview_loop_app.interview;

public class InterviewNotFoundException extends RuntimeException {
    public InterviewNotFoundException(Long applicationId, Long interviewId) {
        super("면접 기록이 없습니다. applicationId=" + applicationId + ", interviewId=" + interviewId);
    }

    public InterviewNotFoundException(Long interviewId) {
        super("면접 기록이 없습니다. id=" + interviewId);
    }
}
