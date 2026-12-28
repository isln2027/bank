package org.isln.notification.configuration;

import java.util.ArrayList;
import java.util.List;

import org.isln.notification.service.sender.BankNotification;
import org.isln.notification.service.sender.NotificationSender;

public class EventStorageNotificationSender implements NotificationSender {
    private List<BankNotification> notifications = new ArrayList<>();

    @Override
    public void send(BankNotification notification) {
        notifications.add(notification);
    }

    public List<BankNotification> get() {
        return notifications;
    }

    public void clear() {
        notifications = new ArrayList<>();
    }
}
