package hei.school.submission;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class SubmissionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Submission> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM submission WHERE id = ?", (rs, i) -> mapSubmission(rs), id)
                .stream()
                .findFirst();
    }

    public Optional<Submission> findByExerciseAndStudent(long exerciseId, long studentId) {
        return jdbcTemplate.query(
                "SELECT * FROM submission WHERE exercise_id = ? AND student_id = ?",
                (rs, i) -> mapSubmission(rs),
                exerciseId,
                studentId)
                .stream()
                .findFirst();
    }

    public long createStarted(long exerciseId, long studentId, LocalDateTime startedAt) {
        String sql = "INSERT INTO submission (exercise_id, student_id, started_at) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[] { "id" });
            statement.setLong(1, exerciseId);
            statement.setLong(2, studentId);
            statement.setTimestamp(3, Timestamp.valueOf(startedAt));
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public long createSubmitted(long exerciseId, long studentId, String content, String repoUrl,
            LocalDateTime submittedAt) {
        String sql = "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) "
                + "VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[] { "id" });
            statement.setLong(1, exerciseId);
            statement.setLong(2, studentId);
            statement.setString(3, content);
            statement.setString(4, repoUrl);
            statement.setTimestamp(5, Timestamp.valueOf(submittedAt));
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void updateSubmission(long id, String content, String repoUrl, LocalDateTime submittedAt) {
        jdbcTemplate.update(
                "UPDATE submission SET content = ?, repo_url = ?, submitted_at = ? WHERE id = ?",
                content,
                repoUrl,
                Timestamp.valueOf(submittedAt),
                id);
    }

    public void updateGrade(long id, BigDecimal rawPoints, String feedback) {
        jdbcTemplate.update(
                "UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                rawPoints,
                feedback,
                id);
    }

    private static Submission mapSubmission(ResultSet rs) throws SQLException {
        Timestamp startedAt = rs.getTimestamp("started_at");
        Timestamp submittedAt = rs.getTimestamp("submitted_at");
        Timestamp gradedAt = rs.getTimestamp("graded_at");
        return new Submission(
                rs.getLong("id"),
                rs.getLong("exercise_id"),
                rs.getLong("student_id"),
                rs.getString("content"),
                rs.getString("repo_url"),
                startedAt == null ? null : startedAt.toLocalDateTime(),
                submittedAt == null ? null : submittedAt.toLocalDateTime(),
                rs.getBigDecimal("raw_points"),
                rs.getString("feedback"),
                gradedAt == null ? null : gradedAt.toLocalDateTime());
    }
}
