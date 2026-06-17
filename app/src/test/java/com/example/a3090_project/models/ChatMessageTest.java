package com.example.a3090_project.models;

import junit.framework.TestCase;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

public class ChatMessageTest {

    User user;
    ChatMessage chatMessage;

    @Before
    public void makeChatObject(){

        user = new User();
        user.setUsername("Test");
        user.setId((long)1);
        user.setPassword("test");
        user.setModerator(false);
        LocalDateTime time = LocalDateTime.of(2025, 1, 1, 1, 1);
        chatMessage = new ChatMessage(user, "this is a test message", time, "Other");
    }


    @Test
    public void testGetUser() {
        Assert.assertEquals(user, chatMessage.getUser());
    }

    @Test
    public void testGetContent() {
        Assert.assertEquals("this is a test message", chatMessage.getContent());
    }

    @Test
    public void testGetTimestamp() {
        LocalDateTime check = LocalDateTime.of(2025,1,1,1,1);
        Assert.assertEquals(check, chatMessage.getTimestamp());
    }

    @Test
    public void testGetReciever() {
        Assert.assertEquals("Other", chatMessage.getReciever());
    }

    @Test
    public void testSetUser() {
        User newUser = new User();
        chatMessage.setUser(newUser);
        Assert.assertEquals(newUser, chatMessage.getUser());
    }

    @Test
    public void testSetContent() {
        String newContent = "New Content";
        chatMessage.setContent(newContent);
        Assert.assertEquals(newContent, chatMessage.getContent());
    }

    @Test
    public void testSetTimestamp() {
        LocalDateTime newTime = LocalDateTime.of(2000,2,2,2,2);
        chatMessage.setTimestamp(newTime);
        Assert.assertEquals(newTime, chatMessage.getTimestamp());
    }

    @Test
    public void testSetReciever() {
        String newReciever = "not others";
        chatMessage.setReciever(newReciever);
        Assert.assertEquals(newReciever, chatMessage.getReciever());
    }


//    @Test
//    public void testToJson() {
//        String expectedTimestamp = "2025-01-01T01:01:00";;
//        String expectedJson = "{\"id\":0,\"roomId\":0,\"user\":{\"id\":1,\"username\":\"Test\",\"password\":\"test\",\"moderator\":false},\"content\":\"this is a test message\",\"timestamp\":\"" + expectedTimestamp + "\",\"reciever\":\"Other\"}";
//
//        String actualJson = chatMessage.toJson();
//
//        Assert.assertEquals(expectedJson, actualJson);
//    }
//
//    @Test
//    public void testToJson() {
//        String compareString = "{\n" +
//                "  \"user\": {\n" +
//                "    \"username\": \"Test\",\n" +
//                "    \"id\": 1,\n" +
//                "    \"password\": \"test\",\n" +
//                "    \"moderator\": false\n" +
//                "  },\n" +
//                "  \"content\": \"this is a test message\",\n" +
//                "  \"timestamp\": \"2025-01-01T01:01:00\",\n" +
//                "  \"reciever\": \"Other\",\n" +
//                "  \"id\": 0,\n" +
//                "  \"roomId\": 0\n" +
//                "}";
//        String jsonString = chatMessage.toJson();
//        Assert.assertEquals(compareString, jsonString);
//
//    }


}