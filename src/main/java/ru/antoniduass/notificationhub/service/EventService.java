package ru.antoniduass.notificationhub.service;

import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.service.notification.NotificationRouter;

@Service
@Validated
public class EventService {
    private final NotificationRouter notificationRouter;

    public EventService(NotificationRouter notificationRouter) {
        this.notificationRouter = notificationRouter;
    }

    public void handleEvent(@Valid EventDTO eventDTO) {
        notificationRouter.route(eventDTO);
    }
}
