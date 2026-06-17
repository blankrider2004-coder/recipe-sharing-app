package com.example.a3090_project.models;

import android.app.Application;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.User;

public class App extends Application {
    private static App instance;
    private Recipe currentRecipe;
    private User currentUser;
    private String currentUserName;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        currentUser = new User();
    }

    public static App getInstance() {
        return instance;
    }

    // Recipe
    public Recipe getCurrentRecipe() {
        return currentRecipe;
    }

    public void setCurrentRecipe(Recipe recipe) {
        this.currentRecipe = recipe;
    }

    // User info
    public void setUser(User user){
        this.currentUser = user;
    }

    public String getCurrentUserName() {
        return currentUser.getUsername();
    }

    public void setCurrentUserName(String name) {
        this.currentUserName = name;
        if (currentUser == null) {
            currentUser = new User();
        }
        currentUser.setUsername(name);
    }

    public void setCurrentUserPassoword(String password){
        currentUser.setPassword(password);
    }

    public User getCurrentUser(){
        return currentUser;
    }
}
