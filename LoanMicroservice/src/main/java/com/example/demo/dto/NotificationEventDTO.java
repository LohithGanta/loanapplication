package com.example.demo.dto;

public class NotificationEventDTO {
    private String recipientEmail;
    private String title;
    private String message;
    private String type;
    private String applicationReference;
    private String applicationStatus;

    public NotificationEventDTO() {}

    public NotificationEventDTO(
            String recipientEmail,
            String title,
            String message,
            String type,
            String applicationReference,
            String applicationStatus) {
        this.recipientEmail = recipientEmail;
        this.title = title;
        this.message = message;
        this.type = type;
        this.applicationReference = applicationReference;
        this.applicationStatus = applicationStatus;
    }

    public String getRecipientEmail() { return recipientEmail; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public String getApplicationReference() { return applicationReference; }
    public String getApplicationStatus() { return applicationStatus; }
}
