package com.example.a3090_project.models;

import com.google.gson.Gson;

import java.util.List;

public class Room {


    private long roomId;
    private String roomName;
    private List<ChatMessage> chatMessages;


    public Room(long id, String name, List<ChatMessage> chatMessages){
        this.roomId = id;
        this.roomName = name;
        this.chatMessages = chatMessages;
    }

    public Room(){

    }

    public long getId() {
        return roomId;
    }

    public void setId(long id) {
        this.roomId = id;
    }

    public String getName() {
        return roomName;
    }

    public void setName(String name) {
        this.roomName = name;
    }


    public String toJson(){
        return new Gson().toJson(this);
    }

    public void fromJson(String jsonIn){
        Room temp = new Gson().fromJson(jsonIn, Room.class);
        this.roomName = temp.roomName;
        this.roomId = temp.roomId;
        this.chatMessages = temp.chatMessages;
    }


    @Override
    public String toString() {
        return "Room{" +
                "id=" + roomId +
                ", name='" + roomName + '\'' +
                '}';
    }


}
