package hei.school.submission.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import hei.school.grading.GradeScale;

@Service
@Order(EmailGradeNotifier.ORDER)
public class EmailGradeNotifier implements GradeNotifier {

    static final int ORDER = 1;
    private static final Logger logger = LoggerFactory.getLogger(EmailGradeNotifier.class);

    private final JavaMailSender mailSender;

    public EmailGradeNotifier(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void notify(GradeNotification notification) {
        String firstName = notification.studentFullName().split(" ")[0];
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo(notification.studentEmail());
        message.setSubject("Kilasy : nouvelle note pour " + notification.exerciseTitle());
        String text = "Bonjour " + firstName + ",\n\n"
                + "Ta note pour « " + notification.exerciseTitle() + " » est disponible : "
                + notification.grade() + "/" + GradeScale.MAX_GRADE + ".\n";
        if (notification.feedback() != null && !notification.feedback().isBlank()) {
            text += "\nCommentaire de l'enseignant : " + notification.feedback() + "\n";
        }
        text += "\nL'équipe Kilasy";
        message.setText(text);
        mailSender.send(message);
        logger.info("Email de note envoyé à {}", notification.studentEmail());
    }
}
