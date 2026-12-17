package hei.school.submission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import hei.school.grading.GradeScale;

final class GradingPolicy {

    private static final BigDecimal PENALTY_PER_DAY = new BigDecimal("0.10");
    private static final BigDecimal MAX_PENALTY = new BigDecimal("0.50");
    private static final BigDecimal PERCENT = BigDecimal.valueOf(100);
    private static final long NO_LATE_DAYS = 0;
    private static final long LATE_DAYS_OFFSET = 1;
    static final int PENALTY_POINTS_SCALE = 2;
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
            return NO_LATE_DAYS;
        }
        LocalDateTime deadlineStart = deadline.atStartOfDay();
        if (!submittedAt.isAfter(deadlineStart)) {
            return NO_LATE_DAYS;
        }
        return ChronoUnit.DAYS.between(deadline, submittedAt.toLocalDate()) + LATE_DAYS_OFFSET;
    }

    static boolean isLate(long daysLate) {
        return daysLate > NO_LATE_DAYS;
    }

    static BigDecimal penaltyRate(long daysLate) {
        return PENALTY_PER_DAY.multiply(BigDecimal.valueOf(daysLate)).min(MAX_PENALTY);
    }

    static int penaltyPercent(long daysLate) {
        return penaltyRate(daysLate).multiply(PERCENT).intValue();
    }

    static BigDecimal gradeOutOf20(BigDecimal points, BigDecimal maxPoints) {
        return points.multiply(GradeScale.MAX_GRADE)
                .divide(maxPoints, GradeScale.GRADE_SCALE, RoundingMode.HALF_UP);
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
        if (daysLate == NO_LATE_DAYS) {
            return marker >= 0 ? base : feedback;
        }
        String note = PENALTY_MARKER + " " + penaltyPercent + " % ("
                + daysLate + (daysLate == LATE_DAYS_OFFSET ? " jour" : " jours") + " de retard).\n"
                + "Note avant pénalité : " + initialGrade + "/" + GradeScale.MAX_GRADE + ".";
        return base.isEmpty() ? note : base + "\n\n" + note;
    }
}
