package ru.antoniduass.notificationhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.antoniduass.notificationhub.model.UserSubscription;

import java.util.Optional;

public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, String> {
    Optional<UserSubscription> findById(String userId);
    Optional<UserSubscription> findByEmail(String email);
    boolean existsById(String userId);
}
