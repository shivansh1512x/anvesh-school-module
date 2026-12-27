package com.anvesh.service;

public class emailverificationevent {

    private final String recipientEmail;
    private final String rawToken;

    public emailverificationevent(String recipientEmail, String rawToken) {
        this.recipientEmail = recipientEmail;
        this.rawToken = rawToken;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getRawToken() {
        return rawToken;
    }
}