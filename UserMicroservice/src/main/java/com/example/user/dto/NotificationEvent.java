package com.example.user.dto;

public class NotificationEvent {
    private String recipientEmail;
    private String title;
    private String message;
    private String type;
    private String applicationReference;
    private String applicationStatus;

    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getApplicationReference() { return applicationReference; }
    public void setApplicationReference(String applicationReference) {
        this.applicationReference = applicationReference;
    }
    public String getApplicationStatus() { return applicationStatus; }
    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }
}
