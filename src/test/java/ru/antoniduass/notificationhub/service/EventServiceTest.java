package ru.antoniduass.notificationhub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.exception.UserNotFoundException;
import ru.antoniduass.notificationhub.service.notification.NotificationRouter;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {
    @Mock
    private NotificationRouter notificationRouter;

    @InjectMocks
    private EventService eventService;

    private EventDTO validEventDTO;
    private EventDTO invalidEventDTO;

    @BeforeEach
    void setUp() {
        validEventDTO = new EventDTO();
        validEventDTO.setUserId("user_1");
        validEventDTO.setEventType("ORDER_CONFIRMED");
        validEventDTO.setPayload(Map.of("orderNumber", "A1B2C3"));

        invalidEventDTO = new EventDTO();
        invalidEventDTO.setUserId("");
        invalidEventDTO.setEventType("ORDER_CONFIRMED");
        invalidEventDTO.setPayload(Map.of());
    }

    @Test
    void handleEventValidDTOShouldCallRouteOnes() {
        doNothing().when(notificationRouter).route(validEventDTO);

        eventService.handleEvent(validEventDTO);

        verify(notificationRouter, times(1)).route(validEventDTO);
    }

    @Test
    void handleEventRouterThrowsExceptionShouldPropagateError() {
        doThrow(new IllegalArgumentException("UserID is mandatory"))
                .when(notificationRouter).route(invalidEventDTO);

        assertThrows(IllegalArgumentException.class, () -> {
            eventService.handleEvent(invalidEventDTO);
        });

        verify(notificationRouter, times(1)).route(invalidEventDTO);
    }


}