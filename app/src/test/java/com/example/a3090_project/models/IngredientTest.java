package com.example.a3090_project.models;

import junit.framework.TestCase;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class IngredientTest {

    private Ingredient ingredient;

    @Before
    public void ingredientSetUp(){
        ingredient = new Ingredient();
        ingredient.setVegetarian(false);
        ingredient.setName("Test");
        ingredient.setId((long ) 1);
        ingredient.setAllergens(new ArrayList<String>());
    }



    @Test
    public void testGetAllergens() {
        List<String> compare = new ArrayList<>();
        Assert.assertEquals(compare, ingredient.getAllergens());
    }

    @Test
    public void testTestGetName() {
        Assert.assertEquals("Test", ingredient.getName());
    }

    @Test
    public void testIsVegetarian() {
        Assert.assertFalse(ingredient.isVegetarian());
    }

    @Test
    public void testSetName() {
        String newName = "Test2";
        ingredient.setName(newName);
        Assert.assertEquals(newName, ingredient.getName());
    }

    @Test
    public void testSetAllergens() {
        ingredient.setAllergens(null);
        Assert.assertNull(ingredient.getAllergens());
    }

    @Test
    public void testSetVegetarian() {
        ingredient.setVegetarian(true);
        Assert.assertTrue(ingredient.isVegetarian());
    }



}