package hei.school.exercise;

import java.time.LocalDate;

public record CreatedExercise(
        long id,
        String title,
        double maxPoints,
        LocalDate deadline,
        Integer chrono) {
}
