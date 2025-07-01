package ru.antoniduass.notificationhub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

import ru.antoniduass.notificationhub.exception.UserAlreadyExistsException;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.repository.UserSubscriptionRepository;
import ru.antoniduass.notificationhub.validation.SubscriptionValidator;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {
    @Mock
    private UserSubscriptionRepository repository;

    @Mock
    private SubscriptionValidator validator;

    @InjectMocks
    private SubscriptionService service;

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
        validTelegramSubscription.setTelegramId("9998887766");
        validTelegramSubscription.setChannels(Set.of("telegram"));
    }

    @Test
    void createSubscriptionShouldCallSaveOnce() {
        when(repository.existsById("user_1")).thenReturn(false);
        when(repository.save(validEmailSubscription)).thenReturn(validEmailSubscription);

        UserSubscription result = service.createSubscription(validEmailSubscription);

        verify(validator, times(1)).validate(validEmailSubscription);
        verify(repository, times(1)).save(validEmailSubscription);
        assertThat(result).isEqualTo(validEmailSubscription);
    }

    @Test
    void createSubscriptionWhenAlreadyExistsShouldThrowConflict() {
        when(repository.existsById("user_1")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> {
            service.createSubscription(validEmailSubscription);
        });

        verify(repository, never()).save(any());
    }

    @Test
    void updateSubscriptionWhenExistsShouldCallSaveOnce() {
        when(repository.existsById("user_1")).thenReturn(true);
        when(repository.save(validEmailSubscription)).thenReturn(validEmailSubscription);

        UserSubscription result = service.updateSubscription(validEmailSubscription);

        verify(validator, times(1)).validate(validEmailSubscription);
        verify(repository, times(1)).save(validEmailSubscription);
        assertThat(result).isEqualTo(validEmailSubscription);
    }

    @Test
    void updateSubscriptionWhenNotExistsShouldThrowNotFound() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId("notExistingUser");
        subscription.setEmail("123");
        subscription.setChannels(Set.of("email"));

        when(repository.existsById(subscription.getUserId())).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> {
           service.updateSubscription(subscription);
        });

        verify(repository, never()).save(any());
    }

    @Test
    void createSubscriptionWhenUserIdEmptyShouldThrowIllegalArgumentException() {
        UserSubscription subscription = new UserSubscription();
        subscription.setEmail("test@example.com");
        subscription.setChannels(Set.of("email"));

        doThrow(new IllegalArgumentException("UserId is mandatory"))
                .when(validator).validate(subscription);

        assertThrows(IllegalArgumentException.class, () -> {
            service.createSubscription(subscription);
        });

        verify(validator, times(1)).validate(subscription);
        verify(repository, never()).save(any());
    }

    @Test
    void createSubscriptionWhenEmailMissingButChannelIsEmailShouldThrowError() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId("user_1");
        subscription.setChannels(Set.of("email"));

        doThrow(new IllegalArgumentException("Email is mandatory for the channel 'email'"))
                .when(validator).validate(subscription);

        assertThrows(IllegalArgumentException.class, () -> {
           service.createSubscription(subscription);
        });

        verify(repository, never()).save(any());
    }

    @Test
    void createSubscriptionWhenTelegramMissingButChannelIsTelegramShouldThrowError() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId("user_1");
        subscription.setChannels(Set.of("telegram"));

        doThrow(new IllegalArgumentException("TelegramID is mandatory for the channel 'telegramId'"))
                .when(validator).validate(subscription);

        assertThrows(IllegalArgumentException.class, () -> {
            service.createSubscription(subscription);
        });

        verify(repository, never()).save(any());
    }

    @Test
    void createSubscriptionWhenBothChannelsMissingShouldThrowIllegalArgumentException() {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId("user_1");
        subscription.setChannels(Set.of(""));

        doThrow(new IllegalArgumentException("Channels was not indicated"))
                .when(validator).validate(subscription);

        assertThrows(IllegalArgumentException.class, () -> {
            service.createSubscription(subscription);
        });

        verify(repository, never()).save(any());
    }

    @Test
    void deleteSubscriptionWhenExistsShouldCallDeleteOnce() {
        when(repository.existsById("user_1")).thenReturn(true);

        service.deleteSubscription("user_1");

        verify(repository, times(1)).deleteById("user_1");
    }

    @Test
    void deleteSubscriptionWhenNotExistsShouldThrowUserNotFoundException() {
        when(repository.existsById("notExistingUser")).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> {
            service.deleteSubscription("notExistingUser");
        });

        verify(repository, never()).deleteById(anyString());
    }

    @Test
    void getSubscriptionByIdWhenExistsShouldReturnUserSubscription() {
        when(repository.findById("user_1")).thenReturn(Optional.of(validEmailSubscription));

        Optional<UserSubscription> result = service.getSubscriptionById("user_1");

        assertTrue(result.isPresent());
        assertEquals("user_1", result.get().getUserId());
        verify(repository, times(1)).findById("user_1");
    }

    @Test
    void getSubscriptionByIdWhenNotExistsShouldThrowUserNotFoundException() {
        when(repository.findById("notExistingUser")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            service.getSubscriptionById("notExistingUser");
        });

        verify(repository, times(1)).findById("notExistingUser");
    }
}