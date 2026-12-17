package hei.school.submission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

final class GradingPolicy {

    private static final BigDecimal PENALTY_PER_DAY = new BigDecimal("0.10");
    private static final BigDecimal MAX_PENALTY = new BigDecimal("0.50");
    private static final BigDecimal MAX_GRADE = new BigDecimal("20");
    private static final String PENALTY_MARKER = "Pénalité de retard :";

    private GradingPolicy() {
    }

    /**
     * The deadline is a date, so it is considered to be at 00:00 on that day. Any submission
     * after that instant is at least one day late, even if it happens on the deadline day.
     * An exercise without a deadline has no lateness.
     */
    static long lateDays(LocalDate deadline, LocalDateTime submittedAt) {
        if (deadline == null) {
            return 0;
        }
        LocalDateTime deadlineStart = deadline.atStartOfDay();
        if (!submittedAt.isAfter(deadlineStart)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(deadline, submittedAt.toLocalDate()) + 1;
    }

    static BigDecimal penaltyRate(long daysLate) {
        return PENALTY_PER_DAY.multiply(BigDecimal.valueOf(daysLate)).min(MAX_PENALTY);
    }

    static int penaltyPercent(long daysLate) {
        return penaltyRate(daysLate).multiply(BigDecimal.valueOf(100)).intValue();
    }

    static BigDecimal gradeOutOf20(BigDecimal points, BigDecimal maxPoints) {
        return points.multiply(MAX_GRADE).divide(maxPoints, 1, RoundingMode.HALF_UP);
    }

    /**
     * Keeps the teacher's feedback and appends the automatically generated penalty note.
     * Any previous penalty note is removed first so re-grading does not duplicate it.
     */
    static String buildFeedback(String feedback, long daysLate, int penaltyPercent, BigDecimal initialGrade) {
        String base = feedback == null ? "" : feedback.strip();
        int marker = base.indexOf("\n\n" + PENALTY_MARKER);
        if (marker < 0 && base.startsWith(PENALTY_MARKER)) {
            marker = 0;
        }
        if (marker >= 0) {
            base = base.substring(0, marker).stripTrailing();
        }
        if (daysLate == 0) {
            return marker >= 0 ? base : feedback;
        }
        String note = PENALTY_MARKER + " " + penaltyPercent + " % ("
                + daysLate + (daysLate == 1 ? " jour" : " jours") + " de retard).\n"
                + "Note avant pénalité : " + initialGrade + "/20.";
        return base.isEmpty() ? note : base + "\n\n" + note;
    }
}
