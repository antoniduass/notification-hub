package ru.antoniduass.notificationhub.validation;

import org.springframework.stereotype.Component;
import ru.antoniduass.notificationhub.model.UserSubscription;

@Component
public class SubscriptionValidator {
    public void validate(UserSubscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription can not be null");
        }

        if (subscription.getUserId() == null || subscription.getUserId().isBlank()) {
            throw new IllegalArgumentException("UserID is mandatory");
        }

        if (subscription.getChannels() == null || subscription.getChannels().isEmpty()) {
            throw new IllegalArgumentException("Channels was not indicated");
        }

        if (subscription.getChannels().contains("email") &&
                (subscription.getEmail() == null || subscription.getEmail().isBlank())) {
            throw new IllegalArgumentException("Email is mandatory for the channel 'email'");
        }

        if (subscription.getChannels().contains("telegram") &&
                (subscription.getTelegramId() == null || subscription.getTelegramId().isBlank())) {
            throw new IllegalArgumentException("TelegramID is mandatory for the channel 'telegramId'");
        }
    }
}
