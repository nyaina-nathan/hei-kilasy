package hei.school.student;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentController {

    private final StudentService studentService;
    private final TranscriptService transcriptService;

    public StudentController(StudentService studentService, TranscriptService transcriptService) {
        this.studentService = studentService;
        this.transcriptService = transcriptService;
    }

    @GetMapping("/students")
    public List<StudentSummary> list() {
        return studentService.list();
    }

    @GetMapping("/students/{id}/transcript")
    public Map<String, Object> transcript(@PathVariable long id) {
        return transcriptService.build(id);
    }
}
