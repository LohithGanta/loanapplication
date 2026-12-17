package com.example.user.controller;

import com.example.user.dto.NotificationEvent;
import com.example.user.entity.Notification;
import com.example.user.service.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final String internalSecret;

    public NotificationController(
            NotificationService notificationService,
            @Value("${notification.internal-secret}") String internalSecret) {
        this.notificationService = notificationService;
        this.internalSecret = internalSecret;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getNotifications(Authentication authentication) {
        String email = authentication.getName();
        List<Notification> notifications = notificationService.getForUser(email);
        return ResponseEntity.ok(Map.of(
                "notifications", notifications,
                "unreadCount", notificationService.countUnread(email)));
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllRead(Authentication authentication) {
        notificationService.markAllRead(authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/stream", produces = "text/event-stream")
    public SseEmitter stream(Authentication authentication) {
        return notificationService.subscribe(authentication.getName());
    }

    @PostMapping("/internal/events")
    public ResponseEntity<Notification> receiveInternalEvent(
            @RequestHeader("X-Internal-Notification-Secret") String secret,
            @RequestBody NotificationEvent event) {
        if (!internalSecret.equals(secret)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid internal notification secret");
        }
        if (event.getRecipientEmail() == null || event.getRecipientEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipient email is required");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.create(event));
    }
}
