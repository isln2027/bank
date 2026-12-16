package org.isln.cash.contract;

import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.isln.notification.dto.BankEvent;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.mock.MockProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

@TestConfiguration
public class KafkaTestConfiguration {
    @Bean
    public ProducerFactory<String, BankEvent> producerFactory(MockProducer<String, BankEvent> producer) {
        return new MockProducerFactory<>(() -> producer);
    }

    @Bean
    public MockProducer<String, BankEvent> getMockProducer() {
        return new MockProducer<>(
                true,
                null,
                new StringSerializer(),
                new JacksonJsonSerializer<>()
        );
    }

    @Bean
    public KafkaTemplate<String, BankEvent> kafkaTemplate(
            ProducerFactory<String, BankEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
