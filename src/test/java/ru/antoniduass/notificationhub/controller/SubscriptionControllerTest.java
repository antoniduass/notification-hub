package ru.antoniduass.notificationhub.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.service.SubscriptionService;

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = SubscriptionController.class)
class SubscriptionControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubscriptionService subscriptionService;

    @Test
    void createSubscriptionShouldReturnCreated() throws Exception {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId("user_1");
        subscription.setEmail("test@example.com");
        subscription.setChannels(Set.of("email"));

        when(subscriptionService.createSubscription(any(UserSubscription.class))).thenReturn(subscription);

        mockMvc.perform(post("/api/subscriptions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"userId\": \"user_1\", \"email\": \"test@example.com\", \"channels\":[\"email\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("user_1"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void getSubscriptionByIdShouldReturnOk() throws Exception {
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId("user_1");
        subscription.setEmail("test@example.com");

        when(subscriptionService.getSubscriptionById("user_1")).thenReturn(Optional.of(subscription));

        mockMvc.perform(get("/api/subscriptions/user_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("user_1"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void getSubscriptionByIdShouldReturn404() throws Exception {
        when(subscriptionService.getSubscriptionById("user_2")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/subscriptions/user_2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateSubscriptionShouldReturnOk() throws Exception {
        UserSubscription updated = new UserSubscription();
        updated.setUserId("user_1");
        updated.setEmail("new_email@example.com");
        updated.setChannels(Set.of("email", "telegram"));

        when(subscriptionService.updateSubscription(any(UserSubscription.class))).thenReturn(updated);

        mockMvc.perform(put("/api/subscriptions/user_1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"userId\": \"user_1\", \"email\": \"new_email@example.com\", \"channels\":[\"email\",\"telegram\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new_email@example.com"));
    }

    @Test
    void deleteSubscriptionShouldReturnNoContent() throws Exception {
        doNothing().when(subscriptionService).deleteSubscription("user_1");

        mockMvc.perform(delete("/api/subscriptions/user_1"))
                .andExpect(status().isNoContent());
    }
}