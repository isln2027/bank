package org.isln.notification.service.sender;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoggingNotificationSender implements NotificationSender {
    private static final Map<String, String> EVENTS = Map.of(
            "WITHDRAW", "снял наличные",
            "DEPOSIT", "положил деньги на счет",
            "TRANSFER", "перевел деньги"
    );

    @Override
    public void send(BankNotification notification) {
        log.info("Пользователь {} {} в {}{}",
                notification.recipient(),
                getEventDescription(notification),
                Instant.ofEpochMilli(notification.timestamp())
                        .atZone(ZoneId.of("Europe/Moscow"))
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                getMessage(notification)
        );
    }

    private static String getMessage(BankNotification notification) {
        String message = notification.message();
        return message == null ? "" : ": " + message;
    }

    private static String getEventDescription(BankNotification notification) {
        return EVENTS.getOrDefault(notification.eventType(), "что то сделал");
    }
}
