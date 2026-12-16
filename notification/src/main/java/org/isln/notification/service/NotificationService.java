package org.isln.notification.service;

import java.time.Instant;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.isln.notification.dto.BankEvent;
import org.isln.notification.service.sender.BankNotification;
import org.isln.notification.service.sender.NotificationSender;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
//@RequiredArgsConstructor
public class NotificationService {
    public NotificationService(List<NotificationSender> senders) {
        this.senders = senders;
    }

    private final List<NotificationSender> senders;

// for console producer
//    @KafkaListener(
//            topics = "notifications",
//            properties = {
//                    "spring.json.value.default.type=org.isln.notification.dto.BankEvent",
//                    "spring.kafka.consumer.auto-offset-reset=earliest"
//            }
//    )
    @KafkaListener(topics = "notifications")
    public void sendNotifications(BankEvent event) {
        senders.forEach(sender -> sender.send(getNotification(event)));
    }

    private static BankNotification getNotification(BankEvent event) {
        return new BankNotification(event.getRecipient(), event.getMessage(), Instant.now().toEpochMilli());
    }
}
