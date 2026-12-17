package hei.school.submission;

import java.time.LocalDateTime;

public record GradedSubmissionDetail(
        long id,
        String exercise,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime submittedAt,
        boolean late,
        long lateDays,
        int penaltyPercent,
        double rawPoints,
        double grade,
        String feedback) implements SubmissionDetail {
}
