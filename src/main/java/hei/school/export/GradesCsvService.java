package hei.school.export;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.stereotype.Service;

import hei.school.grading.GradeScale;

@Service
public class GradesCsvService {

    private static final double TRUNCATION_FACTOR = Math.pow(10, GradeScale.GRADE_SCALE);

    private final GradesCsvRepository gradesCsvRepository;

    public GradesCsvService(GradesCsvRepository gradesCsvRepository) {
        this.gradesCsvRepository = gradesCsvRepository;
    }

    public String export() {
        List<GradesExportRow> rows = gradesCsvRepository.findAll();
        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        for (GradesExportRow row : rows) {
            String note = "";
            if (row.rawPoints() != null) {
                double n = row.rawPoints().doubleValue() / row.maxPoints().doubleValue()
                        * GradeScale.MAX_GRADE.doubleValue();
                n = Math.floor(n * TRUNCATION_FACTOR) / TRUNCATION_FACTOR;
                note = String.valueOf(n).replace('.', ',');
            }
            csv.append(row.reference()).append(';')
                    .append(row.fullName()).append(';')
                    .append(row.email()).append(';')
                    .append(row.cohort()).append(';')
                    .append(row.title()).append(';')
                    .append(row.deadline() == null ? "" : row.deadline()).append(';')
                    .append(row.submittedAt() == null ? "" : Timestamp.valueOf(row.submittedAt())).append(';')
                    .append(row.late() ? "oui" : "non").append(';')
                    .append(note).append('\n');
        }
        return csv.toString();
    }
}
