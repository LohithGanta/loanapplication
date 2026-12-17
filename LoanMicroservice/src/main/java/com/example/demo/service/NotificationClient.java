package com.example.demo.service;

import com.example.demo.dto.NotificationEventDTO;
import com.example.demo.entity.Loan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Service
public class NotificationClient {

    private static final Logger logger = LoggerFactory.getLogger(NotificationClient.class);

    private final RestTemplate restTemplate;
    private final String userServiceBaseUrl;
    private final String internalSecret;

    public NotificationClient(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${user.service.base-url:http://localhost:8082}") String userServiceBaseUrl,
            @Value("${notification.internal-secret}") String internalSecret) {
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(3))
                .build();
        this.userServiceBaseUrl = userServiceBaseUrl.replaceAll("/+$", "");
        this.internalSecret = internalSecret;
    }

    public void notifySubmitted(Loan loan) {
        send(new NotificationEventDTO(
                loan.getBorrowerEmail(),
                "Application submitted",
                loan.getApplicationReference() + " was submitted successfully and is pending admin review.",
                "APPLICATION_SUBMITTED",
                loan.getApplicationReference(),
                loan.getAdminStatus()));
    }

    public void notifyDecision(Loan loan) {
        String status = loan.getAdminStatus();
        send(new NotificationEventDTO(
                loan.getBorrowerEmail(),
                "Application " + status.toLowerCase(),
                loan.getApplicationReference() + " is now " + status.toLowerCase() + ".",
                "APPLICATION_STATUS",
                loan.getApplicationReference(),
                status));
    }

    private void send(NotificationEventDTO event) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Notification-Secret", internalSecret);
        try {
            restTemplate.postForEntity(
                    userServiceBaseUrl + "/api/notifications/internal/events",
                    new HttpEntity<>(event, headers),
                    Object.class);
        } catch (RestClientException exception) {
            logger.error(
                    "Unable to publish notification for application {}",
                    event.getApplicationReference(),
                    exception);
        }
    }
}
