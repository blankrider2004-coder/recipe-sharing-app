package com.example.a3090_project.models;

import android.util.Log;

import com.google.gson.Gson;

import org.json.JSONObject;

import java.time.LocalDateTime;

public class ChatMessage {

    private long id;
    private long roomId;
    private User user;
    private String content;
    private LocalDateTime timestamp;
    private String reciever;

    public ChatMessage(User user, String msg, LocalDateTime ts, String reciever){
        this.user = user;
        this.content = msg;
        this.reciever = reciever;
        this.timestamp = ts;
    }

    public ChatMessage(User user, String msg, LocalDateTime ts){
        this.user = user;
        this.content = msg;
        this.timestamp = ts;
    }


    //getter methods
    public ChatMessage(){}

    public long getId(){
        return this.id;
    }

    public User getUser() {
        return user;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getReciever() {
        return reciever;
    }

    //setter methods
    public void setUser(User user) {
        this.user = user;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setReciever(String reciever) {
        this.reciever = reciever;
    }

    public long getRoomId() {
        return roomId;
    }

    public void setRoomId(long roomId) {
        this.roomId = roomId;
    }

    public void fromJson(String jsonString){
        ChatMessage temp = new Gson().fromJson(jsonString, ChatMessage.class);
        this.id = temp.getId();
        this.timestamp = temp.getTimestamp();
        this.user = temp.getUser();
        this.content = temp.getContent();
        if(temp.reciever != null) {
            this.reciever = temp.getReciever();
        }
    }

    public String toJson(){return new Gson().toJson(this);}

    public void messageIn(String str){
        //str has format {"id": num, "sender": "username", "message": "Content"}

        try {
            JSONObject jsonObject = new JSONObject(str);

            String sender = jsonObject.getString("sender");
            String message = jsonObject.getString("message");
            if(sender.equals("System") || sender.equals("Notification")) {
                String room = jsonObject.getString("roomID");
            }

            User user = new User();
            user.setUsername(sender);
            this.user = user;
            this.content = message;
            this.roomId = roomId;

        } catch (Exception e){
            Log.e("CatMessage", "Error parsing incoming message: " + e.toString());
        }


    }


    @Override
    public String toString() {
        return "ChatMessage{" +
                "id=" + id +
                ", user=" + user +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                ", reciever='" + reciever + '\'' +
                '}';
    }
}
