package com.example.a3090_project.ui.chatroom;

import android.content.Intent;
import android.util.Log;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a3090_project.models.App;
import com.example.a3090_project.models.WebSocketManager;

public class ChatroomViewModel extends ViewModel {

    //variable declaration
    private static final String TAG = "ChatroomViewModel";
    private static final String URL_START = "ws://coms-3090-055.class.las.iastate.edu:8080/chat/";
    private final MutableLiveData<String> message;


    public LiveData<String> getMessage(){
        return message;
    }

    public ChatroomViewModel() {
        message = new MutableLiveData<>();
    }

    public void connectWebSocket(String roomID){


        String url = URL_START + roomID + "/" +  App.getInstance().getCurrentUser().getUsername();
        WebSocketManager.getInstance().connectWebSocket(url);
        Log.d(TAG, "Connecting to WebSocket through: " + url);
    }

}
