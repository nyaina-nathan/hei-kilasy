package hei.school.export;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record GradesExportRow(
        String reference,
        String fullName,
        String email,
        String cohort,
        String title,
        LocalDate deadline,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        BigDecimal maxPoints,
        boolean late) {
}
