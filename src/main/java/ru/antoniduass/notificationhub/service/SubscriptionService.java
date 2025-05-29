package ru.antoniduass.notificationhub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.antoniduass.notificationhub.exception.UserAlreadyExistsException;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.repository.UserSubscriptionRepository;

import java.util.Optional;

@Service
public class SubscriptionService {
    private UserSubscriptionRepository repository;

    public SubscriptionService(UserSubscriptionRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Optional<UserSubscription> getSubscriptionById(String userId) throws UserNotFoundException {
        Optional<UserSubscription> result = repository.findById(userId);

        if (!result.isPresent()) {
            throw new UserNotFoundException("User with ID " + userId + " not found!");
        }

        return result;
    }

    @Transactional
    public UserSubscription createSubscription(UserSubscription subscription) throws UserAlreadyExistsException {
        validateSubscription(subscription);

        if (repository.existsById(subscription.getUserId())) {
            throw new UserAlreadyExistsException("This ID's already created!");
        }

        return repository.save(subscription);
    }

    @Transactional
    public UserSubscription updateSubscription(UserSubscription subscription) throws UserNotFoundException {
        validateSubscription(subscription);

        if (!repository.existsById(subscription.getUserId())) {
            throw new UserNotFoundException("User with ID " + subscription.getUserId() + " not found!");
        }

        return repository.save(subscription);
    }

    @Transactional
    public void deleteSubscription(String userId) throws UserNotFoundException {
        repository.findById(userId)
                .ifPresentOrElse(
                        subscription -> repository.delete(subscription),
                        () -> { throw new UserNotFoundException("User with ID " + userId + " not found!"); }
                );
    }

    private void validateSubscription(UserSubscription subscription) {
        if (subscription.getChannels() == null || subscription.getChannels().isEmpty()) {
            throw new IllegalArgumentException("Channels to massage are not identified!");
        }

        if (subscription.getChannels().contains("email") && subscription.getEmail() == null) {
            throw new IllegalArgumentException("Email has to be identified!");
        }

    }
}
