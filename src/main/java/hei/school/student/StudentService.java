package hei.school.student;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<StudentSummary> list() {
        return studentRepository.findAll().stream()
                .map(student -> new StudentSummary(
                        student.id(),
                        student.reference(),
                        student.fullName(),
                        student.email(),
                        student.phone(),
                        student.cohort()))
                .toList();
    }
}
