package com.example.a3090_project.models;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.sql.Blob;
import java.util.ArrayList;
import java.util.List;

public class User {

//    private String username;
//    private String password;
//    private int userID;
//    private int[] recipieList;

    private Long id;
    private String username;
    private String password;
    private boolean admin;
    private boolean moderator;
    private byte[] profileImage;
    private List<Recipe> meals;

    private String profileImageBase64;



    public User(){
        this.username = "defualtName";
        this.password = "defaultPass";
        this.profileImage = null;
        this.meals = null;
    }

    public String getUsername(){
        return this.username;
    }
    public String getPassword(){return this.password;}
    public Long getUserID(){return this.id;}

    public List<Recipe> getMeals() {
        return meals;
    }

    public Bitmap getProfileImage() {
        return byteArrayToBitmap(this.profileImage);
    }

    public Long getId() {
        return id;
    }

    public boolean getModerator(){
        return this.moderator;
    }

    public boolean getAdmin(){
        return this.admin;
    }

    //setters
    public void setUsername(String username){this.username = username;}
    public void setPassword(String password){this.password = password;}
    public void setUserID(Long userID){this.id = userID;}

    public void setModerator(boolean moderator) {
        this.moderator = moderator;
    }

    public void addMeals(Recipe meals) {
//        if (this.meals == null) {
//            this.meals = new ArrayList<>();
//        }
        this.meals.add(meals);
    }
    public void setMeals(List<Recipe> meal){this.meals = meal;}

    public void setProfileImage(byte[] profileImage) {
        this.profileImage = profileImage;
    }

    public void setId(Long id) {
        this.id = id;
    }





    public String toJson() {
        return new Gson().toJson(this);
    }



    public void fromJson(String json){
        User temp = new Gson().fromJson(json, User.class);
        this.username = temp.username;
        this.password = temp.password;
        this.id = temp.id;
        this.admin = temp.admin;
        this.moderator = temp.moderator;
        if(temp.meals != null) {
            this.meals = temp.meals;
        }
        this.profileImage = temp.profileImage;

    }



    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("User { \n");
        sb.append("Username: ");
        sb.append(this.getUsername());
        sb.append("\nUserID: ");
        sb.append(this.getUserID());
        sb.append("\nPassword: ");
        sb.append(this.getPassword());

        if(this.getProfileImage() != null) {
            sb.append("\nUserImage: ");
            sb.append(this.getProfileImage().toString());
        }
        if(this.getMeals() != null) {
            sb.append("Recipies: ");
            sb.append(this.getMeals().toString());
        }
        sb.append("\n}");

        return sb.toString();
    }


    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }


    public void bitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        this.profileImage = imageBytes;
    }

    private static Bitmap byteArrayToBitmap(byte[] byteArray) {
        if (byteArray != null && byteArray.length > 0) {
            return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        } else {
            return null;
        }
    }

    public void setProfileImage(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        this.profileImageBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }

//    public Bitmap getProfileImage() {
//        if (profileImageBase64 != null) {
//            byte[] imageBytes = Base64.decode(profileImageBase64, Base64.DEFAULT);
//            return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
//        }
//        return null;
//    }


}
