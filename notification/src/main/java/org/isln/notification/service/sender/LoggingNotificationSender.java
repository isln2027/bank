package org.isln.notification.service.sender;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("!test")
public class LoggingNotificationSender implements NotificationSender {
    @Override
    public void send(BankNotification notification) {
        log.info("Пользователь {} в {}: {}",
                notification.recipient(),
                Instant.ofEpochMilli(notification.timestamp())
                        .atZone(ZoneId.of("Europe/Moscow"))
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                getMessage(notification)
        );
    }

    private static String getMessage(BankNotification notification) {
        String message = notification.message();
        return message == null ? "нет сообщения" :  message;
    }
}
