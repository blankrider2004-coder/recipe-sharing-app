package com.example.a3090_project.ui.notification;

import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.ui.chatroom.ChatAdapter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private static final String TAG = "Notification Adapter";
    private List<Notification> notifs;
    private RecyclerView recycler;

    private OnNotifClickListener listener;

    public interface OnNotifClickListener{
        public void OnNotifClick(Notification notification);
    }



    public NotificationAdapter(List<Notification> arr, RecyclerView recyclerView, OnNotifClickListener listener){
        this.notifs = arr;
        this.recycler = recyclerView;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_notification, parent, false);
        return new NotificationAdapter.NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationAdapter.NotificationViewHolder holder, int position) {
        Notification notif = notifs.get(position);
        Log.d("NotificationAdapter", "Notificaiton: " + notif.toString());
        holder.title.setText(notif.getSender() != null ? notif.getSender() : "System");
        holder.description.setText(notif.getMessage());
        holder.itemView.setOnClickListener(v -> listener.OnNotifClick(notif));

        LocalDateTime timestamp = notif.getTimestamp();
        if (timestamp != null) {
            DateTimeFormatter formatter = null;
            String formattedTime = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
                formattedTime = timestamp.format(formatter);
            }
            holder.time.setText(formattedTime); // Example
        } else {
            holder.time.setText("");
        }
    }



    @Override
    public int getItemCount() {
        return notifs.size();
    }

    public void removeItem(Notification notif){
        int position = notifs.indexOf(notif);
        notifs.remove(position);
        notifyItemRemoved(position);
        Log.d("NotificationAdapter", "Removed notification at position: " + position);

    }



    static class NotificationViewHolder extends RecyclerView.ViewHolder {

        public TextView title, description, time;

        public NotificationViewHolder(@NonNull View itemView){
            super(itemView);
            title = itemView.findViewById(R.id.notificationTitle);
            description = itemView.findViewById(R.id.notificationDesc);
            time = itemView.findViewById(R.id.NotificationTime);
        }
    }
}
