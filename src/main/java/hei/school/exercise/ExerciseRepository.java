package hei.school.exercise;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ExerciseRepository {

    private final JdbcTemplate jdbcTemplate;

    public ExerciseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Exercise> findAll() {
        return jdbcTemplate.query("SELECT * FROM exercise ORDER BY deadline", (rs, i) -> mapExercise(rs));
    }

    public Optional<Exercise> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM exercise WHERE id = ?", (rs, i) -> mapExercise(rs), id)
                .stream()
                .findFirst();
    }

    public long create(long teacherId, String title, String description, double maxPoints,
            LocalDate deadline, Integer chrono) {
        String sql = "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, chrono) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[] { "id" });
            statement.setLong(1, teacherId);
            statement.setString(2, title);
            statement.setString(3, description);
            statement.setDouble(4, maxPoints);
            if (deadline == null) {
                statement.setNull(5, Types.DATE);
            } else {
                statement.setDate(5, java.sql.Date.valueOf(deadline));
            }
            if (chrono == null) {
                statement.setNull(6, Types.INTEGER);
            } else {
                statement.setInt(6, chrono);
            }
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    private static Exercise mapExercise(ResultSet rs) throws SQLException {
        Exercise exercise = new Exercise();
        exercise.setId(rs.getLong("id"));
        exercise.setTeacherId(rs.getLong("teacher_id"));
        exercise.setTitle(rs.getString("title"));
        exercise.setDescription(rs.getString("description"));
        exercise.setMaxPoints(rs.getDouble("max_points"));
        java.sql.Date deadline = rs.getDate("deadline");
        exercise.setDeadline(deadline == null ? null : deadline.toLocalDate());
        exercise.setChrono(rs.getObject("chrono", Integer.class));
        return exercise;
    }
}
