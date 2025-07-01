package ru.antoniduass.notificationhub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.antoniduass.notificationhub.exception.UserAlreadyExistsException;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.repository.UserSubscriptionRepository;
import ru.antoniduass.notificationhub.validation.SubscriptionValidator;

import java.util.Optional;

@Service
public class SubscriptionService {
    private final UserSubscriptionRepository repository;

    private final SubscriptionValidator validator;

    public SubscriptionService(UserSubscriptionRepository repository, SubscriptionValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Transactional
    public Optional<UserSubscription> getSubscriptionById(String userId) throws UserNotFoundException {
        Optional<UserSubscription> result = repository.findById(userId);

        if (result.isEmpty()) {
            throw new UserNotFoundException("User with ID " + userId + " not found!");
        }

        return result;
    }

    @Transactional
    public UserSubscription createSubscription(UserSubscription subscription) throws UserAlreadyExistsException {
        validator.validate(subscription);

        if (repository.existsById(subscription.getUserId())) {
            throw new UserAlreadyExistsException("This ID's already created!");
        }

        return repository.save(subscription);
    }

    @Transactional
    public UserSubscription updateSubscription(UserSubscription subscription) throws UserNotFoundException {
        validator.validate(subscription);

        if (!repository.existsById(subscription.getUserId())) {
            throw new UserNotFoundException("User with ID " + subscription.getUserId() + " not found!");
        }

        return repository.save(subscription);
    }

    @Transactional
    public void deleteSubscription(String userId) throws UserNotFoundException {
        if (!repository.existsById(userId)) {
            throw new UserNotFoundException("User with ID " + userId + " not found!");
        }

        repository.deleteById(userId);
    }
}
