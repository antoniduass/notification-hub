package ru.antoniduass.notificationhub.service.notification;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.service.SubscriptionService;

@Service
public class EmailNotificationService implements NotificationService {
    private final JavaMailSender mailSender;
    private final SubscriptionService subscriptionService;

    public EmailNotificationService(JavaMailSender mailSender, SubscriptionService subscriptionService) {
        this.mailSender = mailSender;
        this.subscriptionService = subscriptionService;
    }

    @Override
    public void sendNotification(String userId, String message) {
        UserSubscription subscription = subscriptionService.getSubscriptionById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found!"));

        if (subscription.getEmail() == null || subscription.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is not indicated for user " + userId);
        }

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(subscription.getEmail());
        mailMessage.setSubject("New event");
        mailMessage.setText(message);

        mailSender.send(mailMessage);
    }
}
