package ru.antoniduass.notificationhub.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.service.EventService;

@RestController
@RequestMapping("/api/events")
@Validated
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> handleEvent(@Valid @RequestBody EventDTO eventDTO) {
        service.handleEvent(eventDTO);
        return ResponseEntity.accepted().build();
    }
}
