package com.example.a3090_project.ui.chatroom;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.models.Room;
import com.example.a3090_project.models.backendConnection;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;

public class RoomFragment extends Fragment {




    private RecyclerView recycler;
    private MaterialButton addRoom;
    private RoomAdapter adapter;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_rooms, container, false);

        recycler = root.findViewById(R.id.rooms_recycler);
        addRoom = root.findViewById(R.id.add_room);
        adapter = new RoomAdapter(new ArrayList<Room>(), recycler, room -> {
            Bundle args = new Bundle();
            args.putString("ROOM_INFO", String.valueOf(room.getId()));
            Log.d("RoomFragment", "ROOM ID: " + room.getId());
            Navigation.findNavController(requireView()).navigate(R.id.nav_chatroom, args);
        });
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setAdapter(adapter);

        getRooms();




        addRoom.setOnClickListener(v -> {
            showInputDialog();
        });




        return root;
    }


    private void showInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Enter room name");

        final EditText input = new EditText(getContext());
        builder.setView(input);

        builder.setPositiveButton("OK", null);
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

                String userInput = input.getText().toString().trim();

                if (userInput.isEmpty()) {
                    input.setError("Room name cannot be empty");
                    return;
                }

                Room room = new Room();
                room.setName(userInput);
                Log.d("RoomFragment", "Sending room json: " + room.toJson());
                System.out.println(room.toJson());
                backendConnection backend = new backendConnection(getContext());

                backend.makeRoom(room.toJson(), new backendConnection.VolleyCallback() {
                    @Override
                    public void onSuccess(String result) {
                        Log.d("RoomFragment", "Room created: " + result);
                        adapter.clearRoomsList();
                        getRooms();
                        dialog.dismiss();
                    }

                    @Override
                    public void onError(String error) {
                        Log.e("RoomFragment", "Error creating room: " + error);
                    }
                });
            });
        });

        dialog.show();
    }


    // update recycler/ rooms
    public void getRooms(){
        backendConnection backend = new backendConnection(getContext());
        backend.getRooms(new backendConnection.VolleyCallback() {
            @Override
            public void onSuccess(String result) {

                JsonArray array = JsonParser.parseString(result).getAsJsonArray();

                for (JsonElement e : array) {
                    Room r = new Gson().fromJson(e, Room.class);
                    adapter.addRoom(r);

                }
                Log.d("RoomFragment" , "Rooms Recieved: "  + array.toString());
            }

            @Override
            public void onError(String error) {
                Log.e("RoomFragment", "Rooms Received Error: " + error);
            }
        });

    }


}
