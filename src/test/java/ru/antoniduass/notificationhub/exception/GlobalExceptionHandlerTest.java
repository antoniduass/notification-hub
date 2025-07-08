package ru.antoniduass.notificationhub.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.antoniduass.notificationhub.controller.EventController;
import ru.antoniduass.notificationhub.event.EventDTO;
import ru.antoniduass.notificationhub.service.EventService;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = EventController.class)
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @Test
    void handleValidationErrorsReturnBadRequest() throws Exception {
        String json = """
                {
                    "eventType": "",
                    "userId": "",
                    "payload": {}
                }
                """;

        mockMvc.perform(post("/api/events")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("eventType is mandatory")))
                .andExpect(content().string(containsString("userId is mandatory")));
    }
    
    @Test
    void handleUserNotFoundExceptionReturnNotFound() throws Exception {
        doThrow(new UserNotFoundException("User is not found"))
                .when(eventService)
                .handleEvent(any(EventDTO.class));

        String json = """
                {
                    "eventType": "ORDER_CONFIRMED",
                    "userId": "notExistingUser",
                    "payload": {}
                }
                """;
        
        mockMvc.perform(post("/api/events")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("User is not found")));
    }
}