package ru.antoniduass.notificationhub.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.antoniduass.notificationhub.model.UserSubscription;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionValidatorTest {
    private SubscriptionValidator validator;

    private UserSubscription validEmailSubscription;
    private UserSubscription validTelegramSubscription;

    @BeforeEach
    void setUp() {
        validEmailSubscription = new UserSubscription();
        validEmailSubscription.setUserId("user_1");
        validEmailSubscription.setEmail("test@example.com");
        validEmailSubscription.setChannels(Set.of("email"));

        validTelegramSubscription = new UserSubscription();
        validTelegramSubscription.setUserId("user_2");
        validTelegramSubscription.setTelegramId("987654321");
        validTelegramSubscription.setChannels(Set.of("telegram"));

        validator = new SubscriptionValidator();
    }

    @Test
    void validateWhenUserIdEmptyShouldThrowIllegalArgumentException() {
        UserSubscription subscription = new UserSubscription();
        subscription.setEmail("test@example.com");
        subscription.setChannels(Set.of("email"));

        assertThrows(IllegalArgumentException.class, () -> {
            validator.validate(subscription);
        });
    }

    @Test
    void validateEmailChannelButNoEmailShouldThrowIllegalArgumentException() {
        validEmailSubscription.setEmail(null);

        assertThrows(IllegalArgumentException.class, () -> {
            validator.validate(validEmailSubscription);
        });
    }

    @Test
    void validateTelegramChannelButNoTelegramIdShouldThrowIllegalArgumentException() {
        validTelegramSubscription.setTelegramId("");

        assertThrows(IllegalArgumentException.class, () -> {
            validator.validate(validTelegramSubscription);
        });
    }

    @Test
    void validateValidEmailSubscriptionShouldNotThrow() {
        assertDoesNotThrow(() -> validator.validate(validEmailSubscription));
    }

    @Test
    void validateValidTelegramSubscriptionShouldNotThrow() {
        assertDoesNotThrow(() -> validator.validate(validTelegramSubscription));
    }
}