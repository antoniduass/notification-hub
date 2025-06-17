package ru.antoniduass.notificationhub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.antoniduass.notificationhub.event.EventDTO;

@Service
public class EventService {
    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    public void handleEvent(EventDTO eventDTO) {
        log.info("Registered event: {}", eventDTO);
    }
}
