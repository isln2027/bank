package org.isln.notification.configuration;

import lombok.extern.slf4j.Slf4j;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoggingRecordRecoverer implements ConsumerRecordRecoverer {

    @Override
    public void accept(ConsumerRecord<?, ?> record, Exception e) {
        log.info("Ошибка обработки сообщения {}={}", record.key(), record.value(), e);
    }
}