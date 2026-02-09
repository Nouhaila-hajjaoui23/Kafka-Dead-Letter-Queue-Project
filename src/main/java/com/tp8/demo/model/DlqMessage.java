package com.tp8.demo.model;

public class DlqMessage {
    private String rawMessage;
    private String errorReason;

    public DlqMessage() {
    }

    public DlqMessage(String rawMessage, String errorReason) {
        this.rawMessage = rawMessage;
        this.errorReason = errorReason;
    }

    // Getters & Setters
    public String getRawMessage() {
        return rawMessage;
    }

    public void setRawMessage(String rawMessage) {
        this.rawMessage = rawMessage;
    }

    public String getErrorReason() {
        return errorReason;
    }

    public void setErrorReason(String errorReason) {
        this.errorReason = errorReason;
    }

    @Override
    public String toString() {
        return "DlqMessage{" +
                "rawMessage='" + rawMessage + '\'' +
                ", errorReason='" + errorReason + '\'' +
                '}';
    }
}