package hei.school.student;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import hei.school.error.DomainException;
import hei.school.grading.GradeScale;

@Service
public class TranscriptService {

    private static final long SECONDS_PER_MINUTE = 60;

    private final StudentRepository studentRepository;
    private final TranscriptRepository transcriptRepository;

    public TranscriptService(StudentRepository studentRepository, TranscriptRepository transcriptRepository) {
        this.studentRepository = studentRepository;
        this.transcriptRepository = transcriptRepository;
    }

    public Map<String, Object> build(long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> DomainException.notFound("Étudiant introuvable"));

        List<TranscriptRow> rows = transcriptRepository.findByStudentId(studentId);
        List<Map<String, Object>> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;

        for (TranscriptRow row : rows) {
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("exercise", row.title());
            line.put("deadline", row.deadline());
            if (row.chrono() != null) {
                line.put("chrono", row.chrono());
                if (row.startedAt() != null && row.submittedAt() != null) {
                    long seconds = Duration.between(row.startedAt(), row.submittedAt()).getSeconds();
                    line.put("timeTakenMinutes", BigDecimal.valueOf(seconds)
                            .divide(BigDecimal.valueOf(SECONDS_PER_MINUTE), GradeScale.GRADE_SCALE,
                                    RoundingMode.HALF_UP));
                } else {
                    line.put("timeTakenMinutes", null);
                }
            }

            if (row.submissionId() == null || row.submittedAt() == null) {
                if (row.deadline() != null && row.deadline().isBefore(LocalDate.now())) {
                    line.put("status", "NON RENDU");
                } else {
                    line.put("status", "À RENDRE");
                }
                line.put("grade", null);
            } else {
                line.put("submittedAt", row.submittedAt());
                line.put("late", row.deadline() != null
                        && row.submittedAt().toLocalDate().isAfter(row.deadline()));
                if (row.rawPoints() == null) {
                    line.put("status", "EN ATTENTE DE CORRECTION");
                    line.put("grade", null);
                } else {
                    BigDecimal grade = row.rawPoints()
                            .multiply(GradeScale.MAX_GRADE)
                            .divide(row.maxPoints(), GradeScale.GRADE_SCALE, RoundingMode.HALF_UP);
                    line.put("status", "CORRIGÉ");
                    line.put("grade", grade);
                    line.put("feedback", row.feedback());
                    total = total.add(grade);
                    graded++;
                }
            }
            lines.add(line);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.reference());
        report.put("student", student.fullName());
        report.put("email", student.email());
        report.put("cohort", student.cohort());
        report.put("exercises", lines);
        report.put("average", graded == 0 ? null
                : total.divide(BigDecimal.valueOf(graded), GradeScale.AVERAGE_SCALE, RoundingMode.HALF_UP));
        return report;
    }
}
