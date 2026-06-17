package com.example.a3090_project.ui.chatroom;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.util.JsonReader;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.databinding.FragmentChatroomBinding;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.ChatMessage;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.WebSocketListener;
import com.example.a3090_project.models.WebSocketManager;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.java_websocket.handshake.ServerHandshake;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class ChatroomFragment extends Fragment implements WebSocketListener {

    private Button send;
    private EditText input;
    private RecyclerView chatSpace;
    private ChatAdapter adapter;
    private static final String TAG = "ChatroomFragment";
    private ChatroomViewModel chatroomViewModel;
    private String roomID;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_chatroom, container, false);
        try {
            roomID = getArguments().getString("ROOM_INFO");
        }catch (Exception e){
            Log.e(TAG, "Exception Getting Room: " + e.toString() );
        }


        chatroomViewModel = new ViewModelProvider(this).get(ChatroomViewModel.class);

        //link to ui modules
        send = root.findViewById(R.id.sendMessage);
        input= root.findViewById(R.id.newMessage);
        //chat adapter binding to recyler view and on click effect
        chatSpace = root.findViewById(R.id.chatroomrecycler);
        chatSpace.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ChatAdapter(new ArrayList<>(), chatSpace, user -> {
            Bundle args = new Bundle();
            args.putString("USER_JSON", user.toJson());
            Navigation.findNavController(requireView()).navigate(R.id.nav_gallery);
        });
        chatSpace.setAdapter(adapter);

        //Websocket connection
        WebSocketManager.getInstance().setWebSocketListener(ChatroomFragment.this);
        chatroomViewModel.connectWebSocket(roomID);


        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            ChatMessage sendMessage = new ChatMessage();
            sendMessage.setUser(App.getInstance().getCurrentUser());
            sendMessage.setContent(message);

            Log.d(TAG, message);

            if(message.isEmpty()){
                Log.w(TAG, "Send button pressed with no message");
                return;
            }else {
                try {
                    WebSocketManager.getInstance().sendMessage(message);
                    //adapter.addChat(sendMessage);
                    Log.d(TAG, "Broadcast sent for message: " + message);
                    input.setText("");
                } catch (Exception e){
                    Log.e(TAG, "Error sending message: " + e.toString());
                }
            }

        });

    return root;
    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();
        WebSocketManager.getInstance().disconnectWebSocket();
    }

    @Override
    public void onWebSocketMessage(String messageJson) {
        Log.d(TAG, "Recieved Text: " + messageJson);
        try {

            //make if statement to load message history or messages
            JsonElement jsonElement = JsonParser.parseString(messageJson);
            JsonObject jsonObject = jsonElement.getAsJsonObject();


            if(jsonObject.has("type") && jsonObject.get("type").getAsString().equals("history")){
                JsonArray historyArray = jsonObject.getAsJsonArray("messages");

                for(JsonElement element : historyArray){
                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.messageIn(element.toString());

                    requireActivity().runOnUiThread(() -> adapter.addChat(chatMessage));
                }
                Log.d(TAG, "History ADDED");
            }else {

                ChatMessage chatMessage = new ChatMessage();

                chatMessage.messageIn(messageJson);

                requireActivity().runOnUiThread(() -> adapter.addChat(chatMessage));

                Log.d(TAG, "Chat message recieved: " + chatMessage.getUser().getUsername() + ": " + chatMessage.getContent());
            }
        }
        catch (Exception e){
            Log.e(TAG, "Error with incoming mesage: " + e.toString());
        }
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.d(TAG, "Socket closed: " + reason);
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        Log.d(TAG, "Socket opened");
    }

    @Override
    public void onWebSocketError(Exception ex) {
        Log.e(TAG, "WebSocket error: " + ex);
    }

}
