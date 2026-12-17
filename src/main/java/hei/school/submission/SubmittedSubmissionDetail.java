package hei.school.submission;

import java.time.LocalDateTime;

public record SubmittedSubmissionDetail(
        long id,
        String exercise,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime submittedAt,
        boolean late,
        long lateDays,
        int penaltyPercent) implements SubmissionDetail {
}
