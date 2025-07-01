package ru.antoniduass.notificationhub.model;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
@Entity
public class UserSubscription {
    @Id
    @NotBlank(message = "UserID is mandatory")
    private String userId;

    @Column(name = "email")
    private String email;

    @Column(name = "telegram_id", nullable = true)
    private String telegramId;

    @ElementCollection
    @NotNull
    @Size(min = 1, message = "Indicate one channel at least")
    private Set<String> channels;
}
