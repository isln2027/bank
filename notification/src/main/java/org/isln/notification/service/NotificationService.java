package org.isln.notification.service;

import java.time.Instant;
import java.util.List;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.notification.dto.BankEvent;
import org.isln.notification.service.sender.BankNotification;
import org.isln.notification.service.sender.NotificationSender;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final List<NotificationSender> senders;
    private final MeterRegistry meterRegistry;

    @KafkaListener(topics = "notifications")
    public void sendNotifications(BankEvent event) {
        try {
            var rnd = Math.random();
            if (rnd > 0.9) {
                throw new RuntimeException("AAAAA!");
            }
            senders.forEach(sender -> sender.send(getNotification(event)));
        } catch (Exception e) {
            Counter.builder("notification_failed")
                    .tag("login", event.getRecipient())
                    .register(meterRegistry)
                    .increment();
        }
    }

    private static BankNotification getNotification(BankEvent event) {
        return new BankNotification(event.getRecipient(), event.getMessage(), Instant.now().toEpochMilli());
    }
}
