package hei.school.exercise;

public record CreateExerciseCommand(
        String title,
        String description,
        Object maxPoints,
        Object deadline,
        Object chrono,
        Object teacherId) {
}
