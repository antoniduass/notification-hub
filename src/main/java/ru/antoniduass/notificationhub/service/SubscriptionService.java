package ru.antoniduass.notificationhub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    public Optional<UserSubscription> getSubscriptionById(UserSubscription subscription) {
        return repository.findById(subscription.getUserId());
    }

    @Transactional
    public UserSubscription createSubscription(UserSubscription subscription) throws IllegalAccessException {
        validateSubscription(subscription);

        if (repository.existsById(subscription.getUserId())) {
            throw new IllegalAccessException("This ID's already created!");
        }

        return repository.save(subscription);
    }

    @Transactional
    public UserSubscription updateSubscription(UserSubscription subscription) throws IllegalAccessException {
        validateSubscription(subscription);

        if (!repository.existsById(subscription.getUserId())) {
            throw new IllegalAccessException("This ID's not created yet! ");
        }

        return repository.save(subscription);
    }

    @Transactional
    public void deleteSubscription(UserSubscription subscription) throws IllegalAccessException {
        validateSubscription(subscription);

        if (!repository.existsById(subscription.getUserId())) {
            throw new IllegalAccessException("This ID's not created yet!");
        }

        repository.delete(subscription);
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
