package com.example.a3090_project.models;

import android.view.View;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.List;

public class RecipeTest extends TestCase {

    private Recipe meal;
    private User user;

    public void initializeTests(){
        user = new User();
        meal = new Recipe();
        meal.setUser(user);
        meal.setName("Test");
        meal.setRecipe_Score(2);
        meal.setVegetarian(false);
        meal.setAllergens("none");
        meal.setIngredients(new ArrayList<Ingredient>());
        meal.setDescription("This is a test");
    }

    public void testTestGetName() {
        initializeTests();
        assertEquals("Test", meal.getName());
    }

    public void testGetDescription() {
        initializeTests();
        assertEquals("This is a test", meal.getDescription());
    }

    public void testGetRating() {
        initializeTests();
        assertEquals(2, meal.getRating());
    }

    public void testGetUser() {
        initializeTests();
        assertEquals(user, meal.getUser());
    }

    public void testGetIngredients() {
        initializeTests();
        List<Ingredient> test = new ArrayList<>();
        assertEquals(test, meal.getIngredients());
    }

    public void testGetAllergens() {
        initializeTests();
        assertEquals("none", meal.getAllergens());
    }


    public void testTestSetName() {
        initializeTests();
        meal.setName("Name2");
        assertEquals("Name2", meal.getName());
    }

    public void testSetDescription() {
        initializeTests();
        meal.setDescription("New one");
        assertEquals("New one", meal.getDescription());
    }

    public void testSetIngredients() {
        initializeTests();
        meal.setIngredients(null);
        assertNull(meal.getIngredients());
    }

    public void testSetUser() {
        initializeTests();
        User newUser = new User();
        meal.setUser(newUser);
        assertEquals(newUser, meal.getUser());
    }



    public void testSetRecipe_Score() {
        initializeTests();
        meal.setRecipe_Score(5);
        assertEquals(5, meal.getRating());
    }
}