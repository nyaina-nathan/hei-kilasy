package hei.school.submission;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import hei.school.grading.GradeScale;
import hei.school.student.Student;

@Service
public class GradeNotifier {

    private static final Logger logger = LoggerFactory.getLogger(GradeNotifier.class);

    private final JavaMailSender mailSender;

    public GradeNotifier(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void notifyGrade(Student student, String exerciseTitle, BigDecimal grade, String feedback) {
        String firstName = student.fullName().split(" ")[0];
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo(student.email());
        message.setSubject("Kilasy : nouvelle note pour " + exerciseTitle);
        String text = "Bonjour " + firstName + ",\n\n"
                + "Ta note pour « " + exerciseTitle + " » est disponible : " + grade + "/"
                + GradeScale.MAX_GRADE + ".\n";
        if (feedback != null && !feedback.isBlank()) {
            text += "\nCommentaire de l'enseignant : " + feedback + "\n";
        }
        text += "\nL'équipe Kilasy";
        message.setText(text);
        mailSender.send(message);
        logger.info("Email de note envoyé à {}", student.email());

        String phoneNumber = student.phone();
        if (phoneNumber != null && !phoneNumber.isBlank()) {
            logger.info("[SMS] {} : Votre note pour \"{}\" est disponible: {}/{}.",
                    phoneNumber, exerciseTitle, grade, GradeScale.MAX_GRADE);
        }
    }
}
