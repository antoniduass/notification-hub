package ru.antoniduass.notificationhub.service.notification;

import org.springframework.stereotype.Service;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.service.SubscriptionService;

import java.util.List;
import java.util.Map;

@Service
public class NotificationRouter {
    private final SubscriptionService subscriptionService;
    private final List<NotificationService> notificationServices;

    public NotificationRouter(SubscriptionService subscriptionService,
                              List<NotificationService> notificationServices) {
        this.subscriptionService = subscriptionService;
        this.notificationServices = notificationServices;
    }

    public void route(EventDTO eventDTO) {
        String userId = eventDTO.getUserId();
        UserSubscription subscription = subscriptionService.getSubscriptionById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        String message = buildMessage(eventDTO);

        for (NotificationService service : notificationServices) {
            if (shouldUseChannel(subscription, service)) {
                service.sendNotification(userId, message);
            }
        }
    }

    private boolean shouldUseChannel(UserSubscription subscription, NotificationService service) {
        String channel = determineChannel(service.getClass());

        if ("email".equals(channel) && (subscription.getEmail() == null || subscription.getEmail().isBlank())) {
            return false;
        }

        if ("telegram".equals(channel) && (subscription.getTelegramId() == null || subscription.getTelegramId().isBlank())) {
            return false;
        }

        return subscription.getChannels().contains(channel);
    }

    private String determineChannel(Class<? extends NotificationService> serviceClass) {
        if (serviceClass == EmailNotificationService.class) {
            return "email";
        } else if (serviceClass == TelegramNotificationService.class) {
            return "telegram";
        }
        return "";
    }

    private String buildMessage(EventDTO eventDTO) {
        return switch (eventDTO.getEventType()) {
            case "ORDER_CONFIRMED" -> formatOrderConfirmed(eventDTO.getPayload());
            case "PAYMENT_FAILED" -> formatPaymentFailed(eventDTO.getPayload());
            default -> "New event: " + eventDTO.getEventType();
        };
    }

    private String formatOrderConfirmed(Map<String, Object> payload) {
        return String.format("Order #%s successfully confirmed! Amount: %s rubles",
                payload.get("orderNumber"),
                payload.get("totalPrice"));
    }

    private String formatPaymentFailed(Map<String, Object> payload) {
        return String.format("Payment failed on order #%s: %s",
                payload.get("orderId"),
                payload.get("reason"));
    }
}
