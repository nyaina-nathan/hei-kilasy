package hei.school.submission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import hei.school.error.DomainException;
import hei.school.exercise.Exercise;
import hei.school.exercise.ExerciseRepository;
import hei.school.student.Student;
import hei.school.student.StudentRepository;
import hei.school.submission.notification.GradeNotification;
import hei.school.submission.notification.GradeNotificationPublisher;

@Service
public class SubmissionService {

    private static final BigDecimal MIN_POINTS = BigDecimal.ZERO;

    private final SubmissionRepository submissionRepository;
    private final ExerciseRepository exerciseRepository;
    private final StudentRepository studentRepository;
    private final GradeNotificationPublisher notificationPublisher;

    public SubmissionService(SubmissionRepository submissionRepository, ExerciseRepository exerciseRepository,
            StudentRepository studentRepository, GradeNotificationPublisher notificationPublisher) {
        this.submissionRepository = submissionRepository;
        this.exerciseRepository = exerciseRepository;
        this.studentRepository = studentRepository;
        this.notificationPublisher = notificationPublisher;
    }

    @Transactional
    public SubmissionReceipt submit(long exerciseId, SubmitSubmissionCommand command) {
        if (command.studentId() == null) {
            throw DomainException.badRequest("studentId est obligatoire");
        }
        long studentId = ((Number) command.studentId()).longValue();
        String content = command.content();
        String repoUrl = command.repoUrl();
        if ((content == null || content.isBlank()) && (repoUrl == null || repoUrl.isBlank())) {
            throw DomainException.badRequest("Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (repoUrl != null && !repoUrl.isBlank() && !repoUrl.startsWith("https://github.com/")) {
            throw DomainException.badRequest("Le lien doit pointer vers GitHub");
        }

        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> DomainException.notFound("Exercice introuvable"));
        if (studentRepository.findById(studentId).isEmpty()) {
            throw DomainException.notFound("Étudiant introuvable");
        }

        Submission started = submissionRepository.findByExerciseAndStudent(exerciseId, studentId).orElse(null);
        if (started != null && started.submittedAt() != null) {
            throw DomainException.conflict("Cet étudiant a déjà soumis cet exercice");
        }

        Integer chrono = exercise.getChrono();
        LocalDateTime now = LocalDateTime.now();
        if (chrono != null) {
            if (started == null || started.startedAt() == null) {
                throw DomainException.conflict("Cet étudiant n'a pas démarré cet exercice");
            }
            if (now.isAfter(started.startedAt().plusMinutes(chrono))) {
                throw DomainException.unprocessableEntity("Le temps imparti (" + chrono + " minutes) est dépassé");
            }
        }

        long daysLate = GradingPolicy.lateDays(exercise.getDeadline(), now);
        boolean late = GradingPolicy.isLate(daysLate);

        long submissionId;
        if (started != null) {
            submissionId = started.id();
            submissionRepository.updateSubmission(submissionId, content, repoUrl, now);
        } else {
            submissionId = submissionRepository.createSubmitted(exerciseId, studentId, content, repoUrl, now);
        }

        return new SubmissionReceipt(
                submissionId,
                now,
                late,
                daysLate,
                GradingPolicy.penaltyPercent(daysLate),
                late ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
    }

    public SubmissionDetail get(long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> DomainException.notFound("Soumission introuvable"));
        Exercise exercise = exerciseRepository.findById(submission.exerciseId())
                .orElseThrow(() -> DomainException.notFound("Soumission introuvable"));

        if (submission.submittedAt() == null) {
            return new InProgressSubmissionDetail(
                    submission.id(),
                    exercise.getTitle(),
                    submission.studentId(),
                    submission.content(),
                    submission.repoUrl(),
                    submission.startedAt(),
                    null,
                    exercise.getChrono(),
                    "EN COURS");
        }

        long daysLate = GradingPolicy.lateDays(exercise.getDeadline(), submission.submittedAt());
        if (submission.rawPoints() == null) {
            return new SubmittedSubmissionDetail(
                    submission.id(),
                    exercise.getTitle(),
                    submission.studentId(),
                    submission.content(),
                    submission.repoUrl(),
                    submission.submittedAt(),
                    GradingPolicy.isLate(daysLate),
                    daysLate,
                    GradingPolicy.penaltyPercent(daysLate));
        }

        BigDecimal raw = submission.rawPoints();
        BigDecimal max = BigDecimal.valueOf(exercise.getMaxPoints());
        BigDecimal grade = GradingPolicy.gradeOutOf20(raw, max);
        return new GradedSubmissionDetail(
                submission.id(),
                exercise.getTitle(),
                submission.studentId(),
                submission.content(),
                submission.repoUrl(),
                submission.submittedAt(),
                GradingPolicy.isLate(daysLate),
                daysLate,
                GradingPolicy.penaltyPercent(daysLate),
                raw.doubleValue(),
                grade.doubleValue(),
                submission.feedback());
    }

    public GradeResult grade(long id, GradeSubmissionCommand command) {
        if (command.points() == null) {
            throw DomainException.badRequest("points est obligatoire");
        }
        double points = ((Number) command.points()).doubleValue();
        String feedback = command.feedback();

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> DomainException.notFound("Soumission introuvable"));
        if (submission.submittedAt() == null) {
            throw DomainException.conflict("Cette soumission n'a pas encore été rendue");
        }

        Exercise exercise = exerciseRepository.findById(submission.exerciseId())
                .orElseThrow(() -> DomainException.notFound("Soumission introuvable"));
        Student student = studentRepository.findById(submission.studentId())
                .orElseThrow(() -> DomainException.notFound("Soumission introuvable"));

        BigDecimal maxPoints = BigDecimal.valueOf(exercise.getMaxPoints());
        double max = maxPoints.doubleValue();
        if (points < MIN_POINTS.doubleValue() || points > max) {
            throw DomainException.badRequest("Les points doivent être entre " + MIN_POINTS + " et " + max);
        }

        LocalDate deadline = exercise.getDeadline();
        long daysLate = GradingPolicy.lateDays(deadline, submission.submittedAt());
        int penaltyPercent = GradingPolicy.penaltyPercent(daysLate);
        boolean late = GradingPolicy.isLate(daysLate);

        BigDecimal initialPoints = BigDecimal.valueOf(points);
        BigDecimal initialGrade = GradingPolicy.gradeOutOf20(initialPoints, maxPoints);
        BigDecimal penalizedPoints = initialPoints
                .multiply(BigDecimal.ONE.subtract(GradingPolicy.penaltyRate(daysLate)))
                .setScale(GradingPolicy.PENALTY_POINTS_SCALE, RoundingMode.HALF_UP);
        BigDecimal grade = GradingPolicy.gradeOutOf20(penalizedPoints, maxPoints);
        String storedFeedback = GradingPolicy.buildFeedback(feedback, daysLate, penaltyPercent, initialGrade);

        submissionRepository.updateGrade(id, penalizedPoints, storedFeedback);
        GradeNotification notification = new GradeNotification(
                student.fullName(),
                student.email(),
                student.phone(),
                exercise.getTitle(),
                grade,
                feedback);
        notificationPublisher.publish(notification);

        return new GradeResult(
                id,
                penalizedPoints.doubleValue(),
                max,
                grade.doubleValue(),
                late,
                daysLate,
                penaltyPercent,
                storedFeedback);
    }
}
