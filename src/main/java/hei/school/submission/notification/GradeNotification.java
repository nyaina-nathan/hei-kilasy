package hei.school.submission.notification;

import java.math.BigDecimal;

public record GradeNotification(
        String studentFullName,
        String studentEmail,
        String studentPhone,
        String exerciseTitle,
        BigDecimal grade,
        String feedback) {
}
