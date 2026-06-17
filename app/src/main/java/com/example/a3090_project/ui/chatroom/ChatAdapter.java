package com.example.a3090_project.ui.chatroom;

import android.graphics.Color;
import android.graphics.Typeface;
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
import com.example.a3090_project.models.ChatMessage;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.backendConnection;
import com.example.a3090_project.ui.recipe.IngredientsTextAdapter;

import java.util.List;
//making a comment for CICD test
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {


    private List<ChatMessage> messages;
    private RecyclerView recyclerView;

    private OnUserClickListener listener;

    private static final String TAG = "ChatAdapter";

    public ChatAdapter(List<ChatMessage> list, RecyclerView recyclerView){
        this.messages = list;
        this.recyclerView = recyclerView;
    }

    public ChatAdapter(List<ChatMessage> list, RecyclerView recyclerView, OnUserClickListener listener){
        this.messages = list;
        this.recyclerView = recyclerView;
        this.listener = listener;
    }

    public interface OnUserClickListener{
        void OnUserClick(User user);
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.chat_messgae_default, parent, false);
        return new ChatAdapter.ChatViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        //look at list in position given
        ChatMessage messageChat = messages.get(position);
        String username;
        if (messageChat.getUser() != null) {
            username = messageChat.getUser().getUsername();
        }else{
            username = "No user found";
        }

        String message = messageChat.getContent();


        if ("System".equals(username)) {
            holder.textViewUsername.setTextColor(Color.GRAY);
            holder.textViewMessage.setTypeface(null, Typeface.ITALIC);
        } else {
            holder.textViewUsername.setTextColor(Color.BLACK);
            holder.textViewMessage.setTypeface(null, Typeface.NORMAL);
        }
        if(App.getInstance().getCurrentUser().getModerator()){
            holder.deleteChatMessage.setVisibility(View.VISIBLE);
        }

        holder.deleteChatMessage.setOnClickListener(v -> {
            backendConnection backend = new backendConnection(v.getContext());

            backend.deleteChatMessage(messageChat.getId(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d("ChatAdapter", "Deleted Chat: " + messageChat.toString());
                }
                @Override
                public void onError(String error) {
                    Log.e("ChatAdapter", "Delete Chat Error: " + error);
                }
            });
        });

        //set text to item in list
        holder.textViewMessage.setText(message);
        holder.textViewUsername.setText(username);



        backendConnection backend = new backendConnection(recyclerView.getContext());
        User user = new User();
        if(username != "system"){
        backend.searchUsers(username, new backendConnection.VolleyCallback() {
            @Override
            public void onSuccess(String result) {
                Log.d(TAG, "Response recieved: " + result);
                user.fromJson(result);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Response Error: " + error.toString());

            }
        });
        }

        holder.itemView.setOnClickListener(v -> listener.OnUserClick(user));
    }

    public void addChat(ChatMessage message){
        messages.add(message);
        notifyItemInserted(messages.size() -1);
    }


    @Override
    public int getItemCount() {
        return messages != null ? messages.size() : 0;
    }
        static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView textViewUsername;
        TextView textViewMessage;
        Button deleteChatMessage;
        public ChatViewHolder(@NonNull View itemView){
            super(itemView);
            textViewUsername = itemView.findViewById(R.id.username_chatroom);
            textViewMessage = itemView.findViewById(R.id.chat_chatroom);
            deleteChatMessage = itemView.findViewById(R.id.deleteChatMessage);
        }
    }


}
