package ru.antoniduass.notificationhub.event;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class EventDTO {
    @NotBlank(message = "eventType is mandatory")
    private String eventType;

    @NotBlank(message = "userId is mandatory")
    private String userId;
    private Map<String, Object> payload; /// You can replace this with your own conception which this notification service checking
}
