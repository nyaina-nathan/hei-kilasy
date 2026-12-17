package hei.school.student;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TranscriptRow(
        String title,
        LocalDate deadline,
        BigDecimal maxPoints,
        Integer chrono,
        Long submissionId,
        LocalDateTime startedAt,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        String feedback) {
}
