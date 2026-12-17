package hei.school.export;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Grades export for the registrar's office (opened in Excel, semicolon separator).
 */
@RestController
public class GradesCsvController {

    private final GradesCsvService gradesCsvService;

    public GradesCsvController(GradesCsvService gradesCsvService) {
        this.gradesCsvService = gradesCsvService;
    }

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(gradesCsvService.export());
    }
}
