package ru.antoniduass.notificationhub.event;

import lombok.Data;

import java.util.Map;

@Data
public class EventDTO {
    private String eventType;
    private String userId;
    private Map<String, Object> payload; /// You can replace this with your own conception which this notification service checking
}
