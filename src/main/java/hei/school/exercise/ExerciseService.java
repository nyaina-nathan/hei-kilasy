package hei.school.exercise;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import hei.school.error.DomainException;
import hei.school.student.StudentRepository;
import hei.school.submission.Submission;
import hei.school.submission.SubmissionRepository;

@Service
public class ExerciseService {

    private static final Logger logger = LoggerFactory.getLogger(ExerciseService.class);

    private static final double DEFAULT_MAX_POINTS = 20;
    private static final long DEFAULT_TEACHER_ID = 1;
    private static final double MIN_POSITIVE_POINTS = 0;
    private static final int MIN_POSITIVE_CHRONO_MINUTES = 0;

    private final ExerciseRepository exerciseRepository;
    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;

    public ExerciseService(ExerciseRepository exerciseRepository, StudentRepository studentRepository,
            SubmissionRepository submissionRepository) {
        this.exerciseRepository = exerciseRepository;
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
    }

    public List<Exercise> list() {
        return exerciseRepository.findAll();
    }

    public Exercise get(long id) {
        return exerciseRepository.findById(id)
                .orElseThrow(() -> DomainException.notFound("Exercice introuvable"));
    }

    @Transactional
    public StartedExercise start(long exerciseId, StartExerciseCommand command) {
        if (command.studentId() == null) {
            throw DomainException.badRequest("studentId est obligatoire");
        }
        long studentId = ((Number) command.studentId()).longValue();

        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> DomainException.notFound("Exercice introuvable"));
        if (studentRepository.findById(studentId).isEmpty()) {
            throw DomainException.notFound("Étudiant introuvable");
        }

        Submission existing = submissionRepository.findByExerciseAndStudent(exerciseId, studentId).orElse(null);
        if (existing != null) {
            if (existing.submittedAt() != null) {
                throw DomainException.conflict("Cet étudiant a déjà soumis cet exercice");
            }
            throw DomainException.conflict("Cet étudiant a déjà démarré cet exercice");
        }

        LocalDateTime startedAt = LocalDateTime.now();
        submissionRepository.createStarted(exerciseId, studentId, startedAt);

        return new StartedExercise(
                exercise.getId(),
                exercise.getTeacherId(),
                exercise.getTitle(),
                exercise.getDescription(),
                exercise.getMaxPoints(),
                exercise.getDeadline(),
                exercise.getChrono(),
                startedAt);
    }

    public CreatedExercise create(CreateExerciseCommand command) {
        String title = command.title();
        if (title == null || title.trim().isEmpty()) {
            throw DomainException.badRequest("Le titre est obligatoire");
        }

        LocalDate deadline = null;
        if (command.deadline() != null) {
            try {
                deadline = LocalDate.parse((String) command.deadline());
            } catch (Exception ex) {
                throw DomainException.badRequest("L'échéance doit être au format AAAA-MM-JJ");
            }
            if (deadline.isBefore(LocalDate.now())) {
                throw DomainException.badRequest("L'échéance doit être dans le futur");
            }
        }

        double maxPoints = DEFAULT_MAX_POINTS;
        if (command.maxPoints() != null) {
            maxPoints = ((Number) command.maxPoints()).doubleValue();
        }
        if (maxPoints <= MIN_POSITIVE_POINTS) {
            throw DomainException.badRequest("Le barème doit être positif");
        }

        Integer chrono = null;
        if (command.chrono() != null) {
            if (!(command.chrono() instanceof Number)) {
                throw DomainException.badRequest("Le chrono doit être un nombre de minutes");
            }
            chrono = ((Number) command.chrono()).intValue();
            if (chrono <= MIN_POSITIVE_CHRONO_MINUTES) {
                throw DomainException.badRequest("Le chrono doit être un nombre de minutes positif");
            }
        }

        if (deadline == null && chrono == null) {
            throw DomainException.badRequest("L'échéance ou le chrono est obligatoire");
        }

        // TODO: get the logged-in teacher once authentication exists
        long teacherId = DEFAULT_TEACHER_ID;
        if (command.teacherId() != null) {
            teacherId = ((Number) command.teacherId()).longValue();
        }

        long id = exerciseRepository.create(teacherId, title, command.description(), maxPoints, deadline, chrono);
        logger.info("Nouvel exercice créé : {} (id {})", title, id);
        return new CreatedExercise(id, title, maxPoints, deadline, chrono);
    }
}
