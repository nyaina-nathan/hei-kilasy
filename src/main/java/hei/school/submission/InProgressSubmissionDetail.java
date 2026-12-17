package hei.school.submission;

import java.time.LocalDateTime;

public record InProgressSubmissionDetail(
        long id,
        String exercise,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime startedAt,
        LocalDateTime submittedAt,
        Integer chrono,
        String status) implements SubmissionDetail {
}
