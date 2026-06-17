//package com.example.a3090_project.models;
//
//import com.example.a3090_project.ui.notification.Notification;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class NotificationManager {
//    private static NotificationManager instance;
//    private final List<Notification> notificationList = new ArrayList<>();
//
//    private NotificationManager() {}
//
//    public static synchronized NotificationManager getInstance() {
//        if (instance == null) {
//            instance = new NotificationManager();
//        }package com.example.a3090_project.models;
//
//import com.example.a3090_project.ui.notification.Notification;
//
//import java.util.ArrayList;
//import java.util.List;
//
//        public class NotificationManager {
//            private static com.example.a3090_project.models.NotificationManager instance;
//            private final List<Notification> notificationList = new ArrayList<>();
//
//            private NotificationManager() {}
//
//            public static synchronized com.example.a3090_project.models.NotificationManager getInstance() {
//                if (instance == null) {
//                    instance = new com.example.a3090_project.models.NotificationManager();
//                }
//                return instance;
//            }
//
//            public synchronized void addNotification(Notification notif) {
//                notificationList.add(notif);
//            }
//
//            public synchronized List<Notification> getNotifications() {
//                return new ArrayList<>(notificationList);
//            }
//
//            public synchronized void clearNotifications() {
//                notificationList.clear();
//            }
//        }
//
//
//        return instance;
//    }
//
//    public synchronized void addNotification(Notification notif) {
//        notificationList.add(notif);
//    }
//
//    public synchronized List<Notification> getNotifications() {
//        return new ArrayList<>(notificationList);
//    }
//
//    public synchronized void clearNotifications() {
//        notificationList.clear();
//    }
//}
//
