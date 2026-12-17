package hei.school.student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    public StudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Student> findAll() {
        return jdbcTemplate.query(
                "SELECT id, reference, full_name, email, phone, cohort FROM student ORDER BY full_name",
                (rs, i) -> mapStudent(rs));
    }

    public Optional<Student> findById(long id) {
        return jdbcTemplate.query(
                "SELECT id, reference, full_name, email, phone, cohort FROM student WHERE id = ?",
                (rs, i) -> mapStudent(rs),
                id)
                .stream()
                .findFirst();
    }

    private static Student mapStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getLong("id"),
                rs.getString("reference"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("cohort"));
    }
}
