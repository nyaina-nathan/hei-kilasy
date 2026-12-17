package hei.school.export;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class GradesCsvRepository {

    private final JdbcTemplate jdbcTemplate;

    public GradesCsvRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<GradesExportRow> findAll() {
        return jdbcTemplate.query(
                "SELECT st.reference, st.full_name, st.email, st.cohort, e.title, e.deadline, "
                        + "s.submitted_at, s.raw_points, e.max_points, "
                        + "(e.deadline IS NOT NULL AND s.submitted_at::date > e.deadline) AS late "
                        + "FROM submission s JOIN student st ON st.id = s.student_id "
                        + "JOIN exercise e ON e.id = s.exercise_id "
                        + "WHERE s.submitted_at IS NOT NULL "
                        + "ORDER BY st.full_name, e.deadline",
                (rs, i) -> mapRow(rs));
    }

    private static GradesExportRow mapRow(ResultSet rs) throws SQLException {
        java.sql.Date deadline = rs.getDate("deadline");
        Timestamp submittedAt = rs.getTimestamp("submitted_at");
        return new GradesExportRow(
                rs.getString("reference"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("cohort"),
                rs.getString("title"),
                deadline == null ? null : deadline.toLocalDate(),
                submittedAt == null ? null : submittedAt.toLocalDateTime(),
                rs.getBigDecimal("raw_points"),
                rs.getBigDecimal("max_points"),
                rs.getBoolean("late"));
    }
}
