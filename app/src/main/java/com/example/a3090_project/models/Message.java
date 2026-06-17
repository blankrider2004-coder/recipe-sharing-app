package com.example.a3090_project.models;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.time.LocalDate;
import java.time.LocalTime;

public class Message {


    private Long id;
    private String content;
    private String date;
    private String time;
    private long userId;
    private User user;  // change to long userID - harder
    private long mealId;
    private Recipe meal; // change to long mealID - this is easy
    private long score;


    public Message(String date, String time, String content){
        this.date = date;
        this.time = time;
        this.content = content;
    }

    public Message(){

    }

    //Declaration of Getters and Setters
    public long getUserID() {
        return userId;
    }

    public void setUserID(long userID) {
        this.userId = userID;
    }

    public long getMealID() {
        return mealId;
    }

    public void setMealID(long mealID) {
        this.mealId = mealID;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getScore() {
        return this.score;
    }

    public void setScore(Long score) {
        this.score = score;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Recipe getMeal() {
        return meal;
    }

    public void setMeal(Recipe meal) {
        this.meal = meal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("content", content);
        json.addProperty("userId", userId);

        return json.toString();
    }


    public void fromJson(String json){
        Message temp = new Gson().fromJson(json, Message.class);

        this.date = temp.date;
        this.time = temp.time;
        this.content = temp.content;
        this.score = temp.score;
        this.mealId = temp.mealId;
        this.userId = temp.userId;
    }
}
