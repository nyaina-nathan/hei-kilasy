package hei.school.student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TranscriptRepository {

    private final JdbcTemplate jdbcTemplate;

    public TranscriptRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TranscriptRow> findByStudentId(long studentId) {
        return jdbcTemplate.query(
                "SELECT e.title, e.deadline, e.max_points, e.chrono, s.id AS submission_id, "
                        + "s.started_at, s.submitted_at, s.raw_points, s.feedback "
                        + "FROM exercise e LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                        + "ORDER BY e.deadline",
                (rs, i) -> mapRow(rs),
                studentId);
    }

    private static TranscriptRow mapRow(ResultSet rs) throws SQLException {
        java.sql.Date deadline = rs.getDate("deadline");
        Timestamp startedAt = rs.getTimestamp("started_at");
        Timestamp submittedAt = rs.getTimestamp("submitted_at");
        return new TranscriptRow(
                rs.getString("title"),
                deadline == null ? null : deadline.toLocalDate(),
                rs.getBigDecimal("max_points"),
                rs.getObject("chrono", Integer.class),
                rs.getObject("submission_id", Long.class),
                startedAt == null ? null : startedAt.toLocalDateTime(),
                submittedAt == null ? null : submittedAt.toLocalDateTime(),
                rs.getBigDecimal("raw_points"),
                rs.getString("feedback"));
    }
}
