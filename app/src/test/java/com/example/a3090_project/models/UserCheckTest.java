package com.example.a3090_project.models;

import android.provider.Contacts;

import junit.framework.TestCase;

public class UserCheckTest extends TestCase {

    private UserCheck userCheck;

    public void initTests(){
        userCheck = new UserCheck();
        userCheck.setPassword("Test");;
        userCheck.setUsername("Test");
    }

    public void testSetPassword() {
        initTests();
        userCheck.setPassword("Test1");
        assertEquals("Test1", userCheck.getPassword());
    }

    public void testSetUsername() {
        initTests();
        userCheck.setUsername("Test1");
        assertEquals("Test1", userCheck.getUsername());
    }

    public void testGetUsername() {
        initTests();
        assertEquals("Test", userCheck.getUsername());
    }

    public void testGetPassword() {
        initTests();
        assertEquals("Test", userCheck.getPassword());
    }
}