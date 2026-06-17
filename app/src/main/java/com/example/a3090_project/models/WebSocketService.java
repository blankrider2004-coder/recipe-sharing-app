package com.example.a3090_project.models;


import android.annotation.SuppressLint;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.a3090_project.ui.notification.Notification;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebSocketService extends Service {

    private static final List<Notification>
            notificationCache = new ArrayList<>();

    public static List<com.example.a3090_project.ui.notification.Notification> getNotificationCache() {
        return notificationCache;
    }


    // key to WebSocketClient obj mapping - for multiple WebSocket connections
    private final Map<String, WebSocketClient> webSockets = new HashMap<>();

    public WebSocketService() {}

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            Log.d("WebSocketService", "Received intent action: " + action);
            if ("CONNECT".equals(action)) {
                String url = intent.getStringExtra("url");
                String key = intent.getStringExtra("key");
                Log.d("WebSocketService", "Attempting to connect to " + url + " with key: " + key);
                connectWebSocket(key, url);
            } else if ("DISCONNECT".equals(action)) {
                String key = intent.getStringExtra("key");
                Log.d("WebSocketService", "Disconnecting WebSocket for key: " + key);
                disconnectWebSocket(key);
            }
        }
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(messageReceiver, new IntentFilter("SendWebSocketMessage"));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        for (WebSocketClient client : webSockets.values()) {
            client.close();
        }
        LocalBroadcastManager.getInstance(this).unregisterReceiver(messageReceiver);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }


    private void connectWebSocket(String key, String url) {

        try {
            URI serverUri = URI.create(url);
            WebSocketClient webSocketClient = new WebSocketClient(serverUri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("WebSocketService", "Connected to WebSocket: " + url);
                }


                @Override
                public void onMessage(String message) {
                    Log.d("WebSocketService", "Message Recieved: " + message);
                    cacheAndBroadcastNotification(message, key);
                }

                private void cacheAndBroadcastNotification(String messageJson, String key) {
                    try {
                        JsonElement jsonElement = JsonParser.parseString(messageJson);
                        JsonObject jsonObject = jsonElement.getAsJsonObject();


                        Gson gson = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            gson = new GsonBuilder()
                                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                                    .create();
                        }

                        if (jsonObject.has("type") && jsonObject.get("type").getAsString().equals("history")) {

                            JsonArray historyArray = jsonObject.getAsJsonArray("notifications");

                            notificationCache.clear();
                            for (JsonElement element : historyArray) {

                                com.example.a3090_project.ui.notification.Notification notif =
                                        gson.fromJson(element, com.example.a3090_project.ui.notification.Notification.class);
                                notificationCache.add(0, notif);
                            }
                        } else {

                            com.example.a3090_project.ui.notification.Notification notif =
                                    gson.fromJson(messageJson, com.example.a3090_project.ui.notification.Notification.class);
                            if (notif != null) {
                                notificationCache.add(0, notif);
                            }
                        }
                    } catch (Exception e) {
                        Log.e("WebSocketService", "Error parsing/caching WebSocket message: " + e.getMessage());
                    }

                    Intent intent = new Intent("WebSocketMessageReceived");
                    intent.putExtra("key", key);
                    LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(intent);
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("WebSocketService", "WebSocket error for " + key + ": ", ex);
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("WebSocketService", "WebSocket Closed: " + key);
                }
            };

            webSocketClient.connect();
            webSockets.put(key, webSocketClient);

        } catch (Exception e) {
            Log.e("WebSocketService", "Exception in connectWebSocket: ", e);
        }
    }


    private BroadcastReceiver messageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            String message = intent.getStringExtra("message");
            Log.d("WebSocketService", "BroadcastReceiver: Sending message for key=" + key + ": " + message);

            WebSocketClient webSocket = webSockets.get(key);
            if (webSocket != null) {
                webSocket.send(message);
                Log.d("WebSocketService", "Message sent successfully: " + message);
            }
        }


    };

    private void disconnectWebSocket(String key) {
        if (webSockets.containsKey(key)) {
            webSockets.get(key).close();
            Log.d("WebSocketService", "WebSocket Connection Closed");
        }
    }

    private static class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {

        @SuppressLint("NewApi")
        private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    out.value(formatter.format(value));
                }
            }
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            if (in.peek() == com.google.gson.stream.JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                return LocalDateTime.parse(in.nextString(), formatter);
            }
            return null;
        }
    }


}