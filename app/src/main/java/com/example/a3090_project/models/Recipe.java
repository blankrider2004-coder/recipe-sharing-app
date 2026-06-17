package com.example.a3090_project.models;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.sql.Blob;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Recipe {


    private String instructions;
    private List<Ingredient> ingredients;
//    private List<String> allergens;

    private Boolean vegetarian;
//    private double recipe_score;
    private double difficulty_score;
    private double cost_score;


// recipe variable definitions according to the back end

    private Long id;

    private String mealName;
    private long rating;
    private String image;       // store as URL or image path
    private String allergens;   // comma-separated allergens
    private String videoLink;   // YouTube/tutorial link

    private User user;



    public Recipe(){
        this.mealName = "";
        this.user = null;
        this.instructions = "";
        this.ingredients = null;
        this.allergens = "";
        this.vegetarian = false;
    }

    public String getName(){
        return this.mealName;
    }

    public String getDescription(){
        return this.instructions;
    }

    public long getRating(){
        return this.rating;
    }

    public String getDifficutly(){
        return String.valueOf(this.difficulty_score);
    }

    public String getPrice(){
        return String.valueOf(this.cost_score);
    }

    public Long getId(){
        return this.id;
    }

    public String getImage(){
        return this.image;
    }
    public User getUser(){
        return this.user;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public String getAllergens() {
        return allergens;
    }

    public int getIsVegetarian(){
        if(vegetarian){
            return View.VISIBLE;
        }else {
            return View.INVISIBLE;
        }
    }
    //setters
    public void setRecipe_image(String img){this.image = img;}
    public void setName(String name){this.mealName = name;}

    public void setDescription(String desc){this.instructions = desc;}
    public void setIngredients(List<Ingredient> ingredient){this.ingredients = ingredient;}
    public void setUser(User user){ this.user = user;}
    // Accept a List<String> and convert it to a single comma-separated String
    public void setAllergens(String allergenList) {
        if (allergenList != null && !allergenList.isEmpty()) {
            this.allergens = String.join(", ", allergenList);
        } else {
            this.allergens = "";
        }
    }

    // Overload to accept a String array
    public void setAllergens(String[] allergenArray) {
        if (allergenArray != null && allergenArray.length > 0) {
            this.allergens = String.join(", ", allergenArray);
        } else {
            this.allergens = "";
        }
    }





    public void setVegetarian(boolean veg){this.vegetarian = veg;}
    public void setRecipe_Score(long val){this.rating = val;}
    public void setDifficulty_score(double val){this.difficulty_score = val;}
    public void setCost_score(double val){this.cost_score = val;}




    // json calls in recipe object

    // Recipe.java
    public void fromJson(String json) {

        Recipe temp = new Gson().fromJson(json, Recipe.class);
        if (temp == null) {
            // JSON was invalid — skip or handle gracefully
            return;
        }
        this.id = temp.id;
        this.mealName = temp.mealName;
        this.user = temp.user;
        this.instructions = temp.instructions;
        this.ingredients = temp.ingredients;
        this.allergens = temp.allergens;
        this.vegetarian = temp.vegetarian;
        this.rating = temp.rating;
        this.difficulty_score = temp.difficulty_score;
        this.cost_score = temp.cost_score;

    }


    // Convert Recipe object -> JSON
    public String toJson() {
        return new Gson().toJson(this);
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Recipe {\n");
        sb.append("  id: ").append(id).append(",\n");
        sb.append("  mealName: ").append(mealName).append(",\n");
        sb.append("  instructions: ").append(instructions).append(",\n");
        sb.append("  rating: ").append(rating).append(",\n");
        sb.append("  allergens: ").append(allergens).append(",\n");
        sb.append("  vegetarian: ").append(vegetarian).append(",\n");
        sb.append("  difficulty_score: ").append(difficulty_score).append(",\n");
        sb.append("  cost_score: ").append(cost_score).append(",\n");
        sb.append("  User: ").append(user).append(",\n");

        // Handle ingredient list
        sb.append("  ingredients: [\n");
        if (ingredients != null && !ingredients.isEmpty()) {
            for (Ingredient ing : ingredients) {
                sb.append("    { id: ").append(ing.getId())
                        .append(", name: ").append(ing.getName())
                        .append(", vegetarian: ").append(ing.isVegetarian())
                        .append(", allergens: ").append(ing.getAllergens())
                        .append(" },\n");
            }
        } else {
            sb.append("    (none)\n");
        }
        sb.append("  ]\n");
        sb.append("}");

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
        //this.profileImage = imageBytes;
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
        //this.profileImageBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }

//    public Bitmap getProfileImage() {
//        if (profileImageBase64 != null) {
//            byte[] imageBytes = Base64.decode(profileImageBase64, Base64.DEFAULT);
//            return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
//        }
//        return null;
//    }
    
}
