package ru.antoniduass.notificationhub.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.antoniduass.notificationhub.model.UserSubscription;
import ru.antoniduass.notificationhub.service.SubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) {
        this.service = service;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserSubscription> getSubscriptionById(@PathVariable String userId) {
        return service.getSubscriptionById(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<UserSubscription> createSubscription(@RequestBody UserSubscription subscription) {
        UserSubscription created = service.createSubscription(subscription);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserSubscription> updateSubscription(
            @PathVariable String userId,
            @RequestBody UserSubscription updated) {

        updated.setUserId(userId);
        return ResponseEntity.ok(service.updateSubscription(updated));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<UserSubscription> deleteSubscription(@PathVariable String userId) {
        service.deleteSubscription(userId);
        return ResponseEntity.noContent().build();
    }
}
