package hei.school.submission;

public record GradeResult(
        long id,
        double rawPoints,
        double maxPoints,
        double grade,
        boolean late,
        long lateDays,
        int penaltyPercent,
        String feedback) {
}
