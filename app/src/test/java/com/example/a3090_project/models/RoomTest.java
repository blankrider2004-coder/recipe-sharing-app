package com.example.a3090_project.models;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.List;

public class RoomTest extends TestCase {


    private Room room;

    public void initializationTests(){
        room = new Room();
        room.setName("Test");
    }

    public void testTestGetName() {
        initializationTests();
        assertEquals("Test", room.getName());
    }

    public void testTestSetName() {
        initializationTests();
        room.setName("Test2");
        assertEquals("Test2", room.getName());
    }


}