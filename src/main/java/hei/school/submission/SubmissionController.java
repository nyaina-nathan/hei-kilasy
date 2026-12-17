package hei.school.submission;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<SubmissionReceipt> submit(@PathVariable long id, @RequestBody Map<String, Object> body) {
        SubmitSubmissionCommand command = new SubmitSubmissionCommand(
                body.get("studentId"),
                (String) body.get("content"),
                (String) body.get("repoUrl"));
        return ResponseEntity.status(HttpStatus.CREATED).body(submissionService.submit(id, command));
    }

    @GetMapping("/submissions/{id}")
    public SubmissionDetail get(@PathVariable long id) {
        return submissionService.get(id);
    }

    @PutMapping("/submissions/{id}/grade")
    public GradeResult grade(@PathVariable long id, @RequestBody Map<String, Object> body) {
        GradeSubmissionCommand command = new GradeSubmissionCommand(body.get("points"), (String) body.get("feedback"));
        return submissionService.grade(id, command);
    }
}
