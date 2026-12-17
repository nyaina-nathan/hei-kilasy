package hei.school.exercise;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return exerciseService.list();
    }

    @GetMapping("/exercises/{id}")
    public Exercise get(@PathVariable long id) {
        return exerciseService.get(id);
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<StartedExercise> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        StartExerciseCommand command = new StartExerciseCommand(body.get("studentId"));
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseService.start(id, command));
    }

    @PostMapping("/exercises")
    public ResponseEntity<CreatedExercise> create(@RequestBody Map<String, Object> body) {
        CreateExerciseCommand command = new CreateExerciseCommand(
                (String) body.get("title"),
                (String) body.get("description"),
                body.get("maxPoints"),
                body.get("deadline"),
                body.get("chrono"),
                body.get("teacherId"));
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseService.create(command));
    }
}
