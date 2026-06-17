package com.example.a3090_project.models;

import androidx.annotation.NonNull;

import com.google.gson.Gson;

import java.util.List;

public class Ingredient {

    private Long id;
    private String ingredientName;
    private List<String> allergens;
    private boolean vegetarian;

    private List<Recipe> recipes;

    public Ingredient() {
        this.id = null;
        this.ingredientName = null;
        this.allergens = null;
        vegetarian = false;
        this.recipes = null;
    }

    //setters

    public void setName(String name) {
        this.ingredientName = name;
    }

    public void setAllergens(List<String> temp) {
        this.allergens = temp;
    }

    public void setVegetarian(boolean val) {
        this.vegetarian = val;
    }

    public void setId(Long val) {
        this.id = val;
    }

    //getters
    public Long getId() {
        return this.id;
    }

    public List<String> getAllergens() {
        return this.allergens;
    }

    public String getName() {
        return this.ingredientName;
    }

    public boolean isVegetarian() {
        return this.vegetarian;
    }


    //json conversion values
    public String toJson() {
        return new Gson().toJson(this);
    }

    public void fromJson(String json) {
        Ingredient temp = new Gson().fromJson(json, Ingredient.class);
        this.ingredientName = temp.getName();
        this.id = temp.getId();
        this.vegetarian = temp.isVegetarian();
        this.allergens = temp.getAllergens();
        this.recipes = temp.recipes;
    }

    @NonNull
    @Override
    public String toString() {
        return "Ingredient{" +
                "id=" + id +
                ", ingredientName='" + ingredientName + '\'' +
                ", allergens=" + allergens +
                ", vegetarian=" + vegetarian +
                ", recipes=" + recipes +
                '}';
    }
}
