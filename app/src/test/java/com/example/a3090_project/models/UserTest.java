package com.example.a3090_project.models;

import com.example.a3090_project.R;

import junit.framework.TestCase;

public class UserTest extends TestCase {

    private User user;
    private Recipe meal;


    public void initTests(){
        user = new User();
        meal = new Recipe();
        user.setUsername("Test");
        user.setPassword("test");
        user.setModerator(false);

    }

    public void testGetUsername() {
        initTests();
        assertEquals("Test", user.getUsername());
    }

    public void testGetPassword() {
        initTests();
        assertEquals("test", user.getPassword());
    }

    public void testGetModerator() {
        initTests();
        assertFalse(user.getModerator());
    }

    public void testSetUsername() {
        initTests();
        user.setUsername("tests");
        assertEquals("tests", user.getUsername());
    }

    public void testSetPassword() {
        initTests();
        user.setPassword("guh");
        assertEquals("guh", user.getPassword());
    }

    public void testSetModerator() {
        initTests();
        user.setModerator(true);
        assertTrue(user.getModerator());
    }
}