package ru.antoniduass.notificationhub.service;

import org.springframework.stereotype.Service;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.service.notification.NotificationRouter;

@Service
public class EventService {
    private final NotificationRouter notificationRouter;

    public EventService(NotificationRouter notificationRouter) {
        this.notificationRouter = notificationRouter;
    }

    public void handleEvent(EventDTO eventDTO) {
        notificationRouter.route(eventDTO);
    }
}
