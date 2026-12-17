package hei.school.submission.notification;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class GradeNotificationPublisher {

    private final List<GradeNotifier> notifiers;

    public GradeNotificationPublisher(List<GradeNotifier> notifiers) {
        this.notifiers = List.copyOf(notifiers);
    }

    public void publish(GradeNotification notification) {
        for (GradeNotifier notifier : notifiers) {
            notifier.notify(notification);
        }
    }
}
