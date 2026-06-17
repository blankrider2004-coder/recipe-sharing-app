package com.example.a3090_project.models;

import com.example.a3090_project.R;

import junit.framework.TestCase;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.sql.Date;
import java.time.Instant;

public class MessageTest {

    private Message message;
    private User user;
    private Recipe meal;

    @Before
    public void objectSetup(){
        message = new Message();
        user = new User();
        meal = new Recipe();
        user.setUserID((long) 1);
        user.setUsername("TESTUser");
        message.setScore((long)2);
        message.setUser(user);
        message.setMealID((long) 1);
        meal.setName("TESTMeal");
        message.setMeal(meal);
        message.setMealID((long) 1);
        message.setUserID((long) 1);
        message.setContent("This is a test message");
        message.setId((long)1);
    }

    @Test
    public void testGetUserID() {

        Assert.assertEquals(1, message.getUserID());
    }

    @Test
    public void testSetUserID() {

        message.setUserID((long)2);
        Assert.assertEquals(2, message.getUserID());
    }

    @Test
    public void testGetContent() {

        Assert.assertEquals("This is a test message", message.getContent());
    }

    @Test
    public void testSetContent() {

        message.setContent("Test");
        Assert.assertEquals("Test", message.getContent());
    }

    @Test
    public void testGetScore(){
        objectSetup();
        Assert.assertEquals(2, message.getScore());
    }

    @Test
    public void testSetScore(){
        objectSetup();
        message.setScore((long) 5);
        Assert.assertEquals(5, message.getScore());
    }

    @Test
    public void testGetUser() {
        objectSetup();
        Assert.assertEquals(user, message.getUser());
    }

    @Test
    public void testSetUser() {
        objectSetup();
        User newUser = new User();
        message.setUser(newUser);
        Assert.assertEquals(newUser, message.getUser());
    }

    @Test
    public void testGetMeal() {

        Assert.assertEquals(meal, message.getMeal());
    }

    @Test
    public void testSetMeal() {
        objectSetup();
        Recipe newMeal = new Recipe();
        message.setMeal(newMeal);
        Assert.assertEquals(newMeal, message.getMeal());
    }



}