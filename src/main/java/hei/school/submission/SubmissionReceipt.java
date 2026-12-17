package hei.school.submission;

import java.time.LocalDateTime;

public record SubmissionReceipt(
        long id,
        LocalDateTime submittedAt,
        boolean late,
        long lateDays,
        int penaltyPercent,
        String message) {
}
