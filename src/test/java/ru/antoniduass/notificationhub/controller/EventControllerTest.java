package ru.antoniduass.notificationhub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.service.EventService;
import ru.antoniduass.notificationhub.service.SubscriptionService;

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = EventController.class)
class EventControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @Test
    void handleEventShouldReturnAccepted() throws Exception {
        String json = """
                {
                    "eventType": "ORDER_CONFIRMED",
                    "userId": "user_1",
                    "payload": {
                        "orderNumber": "A1B2C3",
                        "totalPrice": 5000
                    }
                }
                """;

        doNothing().when(eventService).handleEvent(any(EventDTO.class));

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isAccepted())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION));
    }

    @Test
    void handleEventShouldThrow400WhenUserIdMissing() throws Exception {
        String json = """
                {
                    "eventType": "ORDER_CONFIRMED",
                    "userId": "",
                    "payload": {}
                }
                """;

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}