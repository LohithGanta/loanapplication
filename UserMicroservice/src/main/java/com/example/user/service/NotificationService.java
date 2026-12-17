package com.example.user.service;

import com.example.user.dto.NotificationEvent;
import com.example.user.entity.Notification;
import com.example.user.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> emitters =
            new ConcurrentHashMap<>();

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Notification create(NotificationEvent event) {
        Notification notification = new Notification();
        notification.setRecipientEmail(event.getRecipientEmail().trim().toLowerCase());
        notification.setTitle(event.getTitle());
        notification.setMessage(event.getMessage());
        notification.setType(event.getType());
        notification.setApplicationReference(event.getApplicationReference());
        notification.setApplicationStatus(event.getApplicationStatus());
        notification.setRead(false);

        Notification saved = repository.save(notification);
        emit(saved);
        return saved;
    }

    public List<Notification> getForUser(String email) {
        return repository.findByRecipientEmailOrderByCreatedAtDesc(email.trim().toLowerCase());
    }

    public long countUnread(String email) {
        return repository.countUnread(email.trim().toLowerCase());
    }

    @Transactional
    public void markAllRead(String email) {
        repository.markAllRead(email.trim().toLowerCase());
    }

    public SseEmitter subscribe(String email) {
        SseEmitter emitter = new SseEmitter(0L);
        String normalizedEmail = email.trim().toLowerCase();
        emitters.computeIfAbsent(normalizedEmail, key -> new CopyOnWriteArrayList<>()).add(emitter);
        emitter.onCompletion(() -> remove(normalizedEmail, emitter));
        emitter.onTimeout(() -> remove(normalizedEmail, emitter));
        emitter.onError(error -> remove(normalizedEmail, emitter));

        try {
            emitter.send(SseEmitter.event().name("connected").data("connected"));
        } catch (IOException exception) {
            remove(normalizedEmail, emitter);
        }
        return emitter;
    }

    private void emit(Notification notification) {
        List<SseEmitter> userEmitters = emitters.get(notification.getRecipientEmail());
        if (userEmitters == null) return;

        for (SseEmitter emitter : userEmitters) {
            try {
                emitter.send(SseEmitter.event().name("notification").data(notification));
            } catch (IOException exception) {
                remove(notification.getRecipientEmail(), emitter);
            }
        }
    }

    private void remove(String email, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> userEmitters = emitters.get(email);
        if (userEmitters == null) return;
        userEmitters.remove(emitter);
        if (userEmitters.isEmpty()) emitters.remove(email, userEmitters);
    }
}
