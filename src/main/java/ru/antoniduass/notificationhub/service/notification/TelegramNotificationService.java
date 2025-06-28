package ru.antoniduass.notificationhub.service.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.DefaultAbsSender;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.service.SubscriptionService;

@Service
public class TelegramNotificationService implements NotificationService {
    private static final Logger log = LoggerFactory.getLogger(TelegramNotificationService.class);

    private final DefaultAbsSender absSender;
    private final SubscriptionService subscriptionService;

    public TelegramNotificationService(DefaultAbsSender absSender, SubscriptionService subscriptionService) {
        this.absSender = absSender;
        this.subscriptionService = subscriptionService;
    }

    @Override
    public void sendNotification(String userId, String message) {
        UserSubscription subscription = subscriptionService.getSubscriptionById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found!"));

        if (subscription.getTelegramId() == null || subscription.getTelegramId().isEmpty()) {
            throw new IllegalArgumentException("TelegramID is not indicated for user " + userId);
        }

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(subscription.getTelegramId());
        sendMessage.setText(message);

        try {
            absSender.execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error("Sending telegram error", e);
        }
    }
}
