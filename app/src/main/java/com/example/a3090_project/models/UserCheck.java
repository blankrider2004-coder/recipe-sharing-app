package com.example.a3090_project.models;

import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

public class UserCheck {

    private String username;
    private String password;



    public UserCheck(){
    this.username = "";
    this.password = "";
    }


    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String toJson() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("username", this.username);
            jsonObject.put("password", this.password);
            return jsonObject.toString();
        } catch (JSONException e) {
            e.printStackTrace();
            return "{}";
        }
    }


    public void fromJson(String json) {
        UserCheck temp = new Gson().fromJson(json, UserCheck.class);
        this.password = temp.password;
        this.username = temp.username;
    }
}
