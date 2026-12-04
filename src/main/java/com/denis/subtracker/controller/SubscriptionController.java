package com.denis.subtracker.controller;


import com.denis.subtracker.dto.CreateSubscriptionRequest;
import com.denis.subtracker.dto.SubscriptionResponse;
import com.denis.subtracker.entity.Subscription;
import com.denis.subtracker.entity.SubscriptionStatus;
import com.denis.subtracker.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public ResponseEntity<SubscriptionResponse> createSubscription(@Valid @RequestBody CreateSubscriptionRequest request) {
        SubscriptionResponse response = subscriptionService.createSubscription(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionResponse>> getSubscriptionsByUserId(@RequestParam UUID userId, @RequestParam(required = false) SubscriptionStatus status){
        List<SubscriptionResponse> response = subscriptionService.getSubscriptionsByUserId(userId, status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> getSubscriptionById(@PathVariable UUID id){
        return ResponseEntity.ok().body(subscriptionService.getSubscriptionById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<SubscriptionResponse> updateSubscriptionStatus(@PathVariable UUID id, SubscriptionStatus status){
        return ResponseEntity.ok().body(subscriptionService.updateSubscriptionStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable UUID id){
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
}
