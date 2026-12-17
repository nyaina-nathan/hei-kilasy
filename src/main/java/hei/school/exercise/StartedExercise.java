package hei.school.exercise;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StartedExercise(
        Long id,
        Long teacherId,
        String title,
        String description,
        double maxPoints,
        LocalDate deadline,
        Integer chrono,
        LocalDateTime startedAt) {
}
