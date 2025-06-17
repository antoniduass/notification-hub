package ru.antoniduass.notificationhub.event;

import java.util.Map;

public class EventDTO {
    private String eventType;
    private String userId;
    private Map<String, Object> payload; /// You can replace this with your own conception which this notification service checking
}
