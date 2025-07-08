package ru.antoniduass.notificationhub.service.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.OngoingStubbing;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.service.SubscriptionService;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationRouterTest {
    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private EmailNotificationService emailNotificationService;

    @Mock
    private TelegramNotificationService telegramNotificationService;

    @InjectMocks
    private NotificationRouter notificationRouter;

    private EventDTO validEventDTO;

    @BeforeEach
    void setUp() {
        validEventDTO = new EventDTO();
        validEventDTO.setUserId("user_1");
        validEventDTO.setEventType("ORDER_CONFIRMED");
        validEventDTO.setPayload(Map.of("orderNumber", "A1B2C3", "totalPrice", 5000));

        notificationRouter = new NotificationRouter(subscriptionService, List.of(emailNotificationService, telegramNotificationService));
    }

    @Test
    void routeWhenUserNotFoundShouldThrowUserNotFoundException() {
        when(subscriptionService.getSubscriptionById(validEventDTO.getUserId())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            notificationRouter.route(validEventDTO);
        });

        verify(emailNotificationService, never()).sendNotification(anyString(), anyString());
        verify(telegramNotificationService, never()).sendNotification(anyString(), anyString());
    }

    @Test
    void routeEmailChannelEnabledShouldCallEmailOnly() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(validEventDTO.getUserId());
        subscription.setEmail("test@example.com");
        subscription.setTelegramId(null);
        subscription.setChannels(Set.of("email"));

        when(subscriptionService.getSubscriptionById(validEventDTO.getUserId())).thenReturn(Optional.of(subscription));
        doNothing().when(emailNotificationService).sendNotification(eq(subscription.getUserId()), anyString());

        notificationRouter.route(validEventDTO);

        verify(emailNotificationService, times(1)).sendNotification(eq(subscription.getUserId()), anyString());
        verify(telegramNotificationService, never()).sendNotification(anyString(), anyString());
    }

    @Test
    void routeTelegramChannelEnabledShouldCallTelegramOnly() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(validEventDTO.getUserId());
        subscription.setTelegramId("987654321");
        subscription.setEmail(null);
        subscription.setChannels(Set.of("telegram"));

        when(subscriptionService.getSubscriptionById(validEventDTO.getUserId())).thenReturn(Optional.of(subscription));
        doNothing().when(telegramNotificationService).sendNotification(eq(subscription.getUserId()), anyString());

        notificationRouter.route(validEventDTO);

        verify(telegramNotificationService, times(1)).sendNotification(eq(subscription.getUserId()), anyString());
        verify(emailNotificationService, never()).sendNotification(anyString(), anyString());
    }

    @Test
    void routeBothChannelsEnabledShouldCallAllServices() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(validEventDTO.getUserId());
        subscription.setTelegramId("987654321");
        subscription.setEmail("test@example.com");
        subscription.setChannels(Set.of("email", "telegram"));

        when(subscriptionService.getSubscriptionById(validEventDTO.getUserId())).thenReturn(Optional.of(subscription));

        doNothing().when(emailNotificationService).sendNotification(eq(subscription.getUserId()), anyString());
        doNothing().when(telegramNotificationService).sendNotification(eq(subscription.getUserId()), anyString());

        notificationRouter.route(validEventDTO);

        verify(emailNotificationService, times(1)).sendNotification(eq(subscription.getUserId()), anyString());
        verify(telegramNotificationService, times(1)).sendNotification(eq(subscription.getUserId()), anyString());
    }

    @Test
    void routeNoEmailForEmailChannelShouldNotSendEmail() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(validEventDTO.getUserId());
        subscription.setTelegramId("987654321");
        subscription.setEmail(null);
        subscription.setChannels(Set.of("email", "telegram"));

        when(subscriptionService.getSubscriptionById(validEventDTO.getUserId())).thenReturn(Optional.of(subscription));
        doNothing().when(telegramNotificationService).sendNotification(eq(subscription.getUserId()), anyString());

        notificationRouter.route(validEventDTO);

        verify(emailNotificationService, never()).sendNotification(eq(subscription.getUserId()), anyString());
    }

    @Test
    void routeOrderConfirmedEventShouldSendFormattedEmail() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(validEventDTO.getUserId());
        subscription.setEmail("test@example.com");
        subscription.setChannels(Set.of("email"));

        when(subscriptionService.getSubscriptionById(validEventDTO.getUserId())).thenReturn(Optional.of(subscription));

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        notificationRouter.route(validEventDTO);

        verify(emailNotificationService, times(1)).sendNotification(eq(subscription.getUserId()), messageCaptor.capture());

        String capturedMessage = messageCaptor.getValue();
        assertTrue(capturedMessage.contains("Order #A1B2C3"));
        assertTrue(capturedMessage.contains("Amount: 5000 rubles"));
    }

    @Test
    void routePaymentFailedEventShouldSendFormattedEmail() {
        EventDTO invalidEventDTO = new EventDTO();
        invalidEventDTO.setUserId("user_1");
        invalidEventDTO.setEventType("PAYMENT_FAILED");
        invalidEventDTO.setPayload(Map.of("orderId", "X1Y2Z3", "reason", "Card declined"));

        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(invalidEventDTO.getUserId());
        subscription.setEmail("test@example.com");
        subscription.setChannels(Set.of("email"));

        when(subscriptionService.getSubscriptionById(invalidEventDTO.getUserId())).thenReturn(Optional.of(subscription));

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        notificationRouter.route(invalidEventDTO);

        verify(emailNotificationService, times(1)).sendNotification(eq(subscription.getUserId()), messageCaptor.capture());

        String capturedMessage = messageCaptor.getValue();
        assertTrue(capturedMessage.contains("Payment failed"));
        assertTrue(capturedMessage.contains("order #X1Y2Z3"));
        assertTrue(capturedMessage.contains("Card declined"));
    }

    @Test
    void routeUnknownEventTypeShouldUserDefaultMessage() {
        validEventDTO.setEventType("NEW_EVENT");

        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(validEventDTO.getUserId());
        subscription.setEmail("test@example.com");
        subscription.setChannels(Set.of("email"));

        when(subscriptionService.getSubscriptionById(validEventDTO.getUserId())).thenReturn(Optional.of(subscription));

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        notificationRouter.route(validEventDTO);

        verify(emailNotificationService, times(1)).sendNotification(eq(subscription.getUserId()), messageCaptor.capture());

        String capturedMessage = messageCaptor.getValue();
        assertTrue(capturedMessage.contains("New event: NEW_EVENT"));
    }
}