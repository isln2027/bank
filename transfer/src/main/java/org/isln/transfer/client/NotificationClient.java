package org.isln.transfer.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.isln.notification.dto.BankEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationClient {
    public static final String TOPIC = "notifications";
    @Autowired
    private final KafkaTemplate<String, BankEvent> kafkaTemplate;

    public void sendTransferNotification(String from, String to, long amount) {
        kafkaTemplate.send(
                        TOPIC,
                        new BankEvent()
                                .setRecipient(from)
                                .setMessage("совершен перевод на сумму %s пользователю %s".formatted(amount, to))
                )
                .whenComplete((sr, e) -> {
                    if (e != null) {
                        ProducerRecord<String, BankEvent> record = sr.getProducerRecord();
                        log.error("Не удалось отправить сообщение в topic={}, key={}, value={}",
                                record.topic(), record.key(), record.value(), e);
                    }
                });
    }
}
