package com.segerapay.wallet;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class NotificationService {
    private final Map<String, List<Notification>> notifications = new HashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(1);

    public NotificationService() {
        add("finance@segerapay.test", "4 customer withdrawal requests are awaiting review.");
        add("admin@segerapay.test", "The daily payout reconciliation is ready to review.");
        add("claims@segerapay.test", "A customer submitted a new payout claim.");
    }

    public synchronized List<Notification> findByEmail(String email) {
        return notifications.getOrDefault(email.toLowerCase(), List.of()).stream()
                .sorted(Comparator.comparing(Notification::createdAt).reversed())
                .toList();
    }

    public synchronized long unreadCount(String email) {
        return notifications.getOrDefault(email.toLowerCase(), List.of()).stream()
                .filter(notification -> !notification.read())
                .count();
    }

    public synchronized void add(String email, String message) {
        String key = email.toLowerCase();
        notifications.computeIfAbsent(key, ignored -> new ArrayList<>())
                .add(new Notification("NT-" + sequence.getAndIncrement(), message, LocalDateTime.now(), false));
    }

    public synchronized boolean markRead(String email, String id) {
        List<Notification> userNotifications = notifications.get(email.toLowerCase());
        if (userNotifications == null) return false;
        for (int i = 0; i < userNotifications.size(); i++) {
            Notification notification = userNotifications.get(i);
            if (notification.id().equals(id)) {
                userNotifications.set(i, notification.asRead());
                return true;
            }
        }
        return false;
    }

    public synchronized void markAllRead(String email) {
        List<Notification> userNotifications = notifications.get(email.toLowerCase());
        if (userNotifications == null) return;
        for (int i = 0; i < userNotifications.size(); i++) {
            userNotifications.set(i, userNotifications.get(i).asRead());
        }
    }
}
