package ru.antoniduass.notificationhub.model;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.Set;

@Data
@Entity
public class UserSubscription {
    @Id
    private String userId;

    @Column(name = "email")
    private String email;

    @Column(name = "telegram_id", nullable = true)
    private String telegramId;

    @ElementCollection
    private Set<String> channels;
}
