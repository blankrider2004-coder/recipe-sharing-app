package com.example.a3090_project.ui.notification;

import com.example.a3090_project.models.User;
import com.google.gson.Gson;

import java.time.LocalDateTime;

public class Notification {

    private long id;
    private boolean read;
    private String message;
    private User recipient;
    private String sender;
    private String link;
    private LocalDateTime timestamp;

    public Notification(String message, String sender, User recipient){
        this.message = message;
        this.sender = sender;
        this.recipient = recipient;
    }

    public Notification(){
    }


    public long getID() {
        return id;
    }

    public void setID(long ID) {
        this.id = ID;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        read = read;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public User getRecipient() {
        return recipient;
    }

    public void setRecipient(User recipient) {
        this.recipient = recipient;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }


    public String toJson() {
        return new Gson().toJson(this);
    }


    public void fromJson(String json){
        Notification temp = new Gson().fromJson(json, Notification.class);
        this.recipient = temp.recipient;
        this.sender = temp.sender;
        this.message = temp.message;
        this.id = temp.id;
        this.read = temp.read;
        this.link = temp.link;
        this.timestamp = temp.timestamp;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", read=" + read +
                ", message='" + message + '\'' +
                ", recipient=" + recipient +
                ", sender='" + sender + '\'' +
                ", link='" + link + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
