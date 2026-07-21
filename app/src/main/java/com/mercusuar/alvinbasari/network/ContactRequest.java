package com.mercusuar.alvinbasari.network;

public class ContactRequest {
    private int topic_id;
    private String message;
    private String phone;
    private String urgency;

    public ContactRequest(int topic_id, String message, String phone, String urgency) {
        this.topic_id = topic_id;
        this.message = message;
        this.phone = phone;
        this.urgency = urgency;
    }

    public int getTopicId() {
        return topic_id;
    }

    public void setTopicId(int topic_id) {
        this.topic_id = topic_id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUrgency() {
        return urgency;
    }

    public void setUrgency(String urgency) {
        this.urgency = urgency;
    }
}
