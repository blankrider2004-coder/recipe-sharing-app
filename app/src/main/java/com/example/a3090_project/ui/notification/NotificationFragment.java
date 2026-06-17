package com.example.a3090_project.ui.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;

import com.example.a3090_project.models.WebSocketService;
import com.example.a3090_project.models.backendConnection;

import com.example.a3090_project.ui.notification.Notification;

import java.util.ArrayList;
import java.util.List;

public class NotificationFragment extends Fragment {


    private RecyclerView notifRecycler;
    private List<Notification> notifications;
    private NotificationAdapter adapter;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_notifications, container, false);

        notifRecycler = root.findViewById(R.id.notificationRecycler);


        notifications = WebSocketService.getNotificationCache();

        adapter = new NotificationAdapter(notifications, notifRecycler, notification -> {
            notification.setRead(true);

            //also remove it from the recycler view and update on backend is read
            backendConnection backend = new backendConnection(requireContext());
            backend.readNotif(notification.getID(), notification.toJson(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d("NotifFragment", "Notification Marked Read: " + result);
                }

                @Override
                public void onError(String error) {
                    Log.e("NotifFragment", "Error marking as read: " + error);
                }
            });

            //remove from the adapter
            adapter.removeItem(notification);
        });

        notifRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        notifRecycler.setAdapter(adapter);

        requireActivity().runOnUiThread(() -> adapter.notifyDataSetChanged());

        return root;
    }


    private BroadcastReceiver notifReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            adapter.notifyDataSetChanged();
            Log.d("NotifFragment", "UI refreshed after new notification/history update.");


        }
    };


    // In NotificationFragment.java -> onStart()
    @Override
    public void onStart() {
        super.onStart();
        LocalBroadcastManager.getInstance(requireContext())
                .registerReceiver(notifReceiver, new IntentFilter("WebSocketMessageReceived"));
    }

    @Override
    public void onStop() {
        super.onStop();
        LocalBroadcastManager.getInstance(requireContext())
                .unregisterReceiver(notifReceiver);
    }

}
