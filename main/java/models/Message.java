package com.instabusiness.app.models;

public class Message {
    public String text;
    public boolean isSent; // true = sent by user, false = received
    public String time;

    public Message(String text, boolean isSent, String time) {
        this.text = text;
        this.isSent = isSent;
        this.time = time;
    }
}
