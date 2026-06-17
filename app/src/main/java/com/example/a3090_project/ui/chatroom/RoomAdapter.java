package com.example.a3090_project.ui.chatroom;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.Room;
import com.example.a3090_project.models.backendConnection;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private List<Room> chatrooms;
    private RecyclerView recyclerView;
    public OnRoomClickListener listener;


    public RoomAdapter(List<Room> chatrooms, RecyclerView recyclerView, OnRoomClickListener listener ){
        this.chatrooms = chatrooms;
        this.recyclerView = recyclerView;
        this.listener = listener;
    }

    public interface OnRoomClickListener{
        void OnRoomClick(Room room);
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.card_rooms, parent, false);
        return new RoomAdapter.RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomAdapter.RoomViewHolder holder, int position){
        Room room = chatrooms.get(position);

        holder.room.setText(room.getName());

        if(App.getInstance().getCurrentUser().getModerator()){
            holder.deleteRoom.setVisibility(View.VISIBLE);
        }

        holder.deleteRoom.setOnClickListener(v -> {
            backendConnection backend = new backendConnection(v.getContext());

            backend.deleteChatRoom(room.getId(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d("RoomAdapter", "Room Sucessfully Deleted: " + room.toString());
                }
                @Override
                public void onError(String error) {
                    Log.e("RoomAdapter", "Error Deleting Room: " + error);
                }
            });
        });


        holder.itemView.setOnClickListener(v -> listener.OnRoomClick(room));
    }


    public void addRoom(Room room){
        chatrooms.add(room);
        notifyItemInserted(chatrooms.size() -1);
    }

    public void clearRoomsList(){
        this.chatrooms = new ArrayList<Room>();
        notifyDataSetChanged();
    }



    @Override
    public int getItemCount() {
    return chatrooms != null ? chatrooms.size() : 0;
}

    static class RoomViewHolder extends RecyclerView.ViewHolder {

        TextView room;
        Button deleteRoom;

        public RoomViewHolder(@NonNull View itemView){
            super(itemView);
            room = itemView.findViewById(R.id.chatroom_room);
            deleteRoom = itemView.findViewById(R.id.deleteChatRoom);
        }

    }

}
