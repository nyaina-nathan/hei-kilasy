package hei.school.submission.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import hei.school.grading.GradeScale;

@Service
@Order(SmsLogGradeNotifier.ORDER)
public class SmsLogGradeNotifier implements GradeNotifier {

    static final int ORDER = 2;
    private static final Logger logger = LoggerFactory.getLogger(SmsLogGradeNotifier.class);

    @Override
    public void notify(GradeNotification notification) {
        String phoneNumber = notification.studentPhone();
        if (phoneNumber != null && !phoneNumber.isBlank()) {
            logger.info("[SMS] {} : Votre note pour \"{}\" est disponible: {}/{}.",
                    phoneNumber, notification.exerciseTitle(), notification.grade(), GradeScale.MAX_GRADE);
        }
    }
}
