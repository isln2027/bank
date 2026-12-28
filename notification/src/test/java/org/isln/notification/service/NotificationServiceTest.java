package org.isln.notification.service;

import java.time.Duration;
import java.util.List;

import org.isln.notification.configuration.EventStorageNotificationSender;
import org.isln.notification.configuration.TestNotificationConfiguration;
import org.isln.notification.dto.BankEvent;
import org.isln.notification.service.sender.BankNotification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@EmbeddedKafka(topics = NotificationServiceTest.NOTIFICATIONS)
@TestPropertySource(
        properties = {
                "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer",
                "spring.kafka.producer.properties.spring.json.value.default.type=org.isln.notification.dto.BankEvent",
                "spring.kafka.producer.properties.spring.json.add.type.headers=false",
                "spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer",
                "spring.kafka.consumer.properties.spring.json.value.default.type=org.isln.notification.dto.BankEvent",
                "spring.kafka.consumer.properties.spring.json.trusted.packages=org.isln.notification.dto",
                "spring.json.use.type.headers=false",
                "spring.kafka.consumer.auto-offset-reset=earliest"
        }
)
@Import(TestNotificationConfiguration.class)
@ActiveProfiles("test")
public class NotificationServiceTest {
    public static final String NOTIFICATIONS = "notifications";
    @Autowired
    private EventStorageNotificationSender sender;
    @Autowired
    private KafkaTemplate<String, BankEvent> kafkaTemplate;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    public void eventsReceivedTest() {
        sender.clear();
        kafkaTemplate.send(NOTIFICATIONS, "notification", new BankEvent().setRecipient("1").setMessage("1"));
        kafkaTemplate.send(NOTIFICATIONS, "notification", new BankEvent().setRecipient("2").setMessage("2"));

        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(100))
                .untilAsserted(
                        () -> {
                            List<BankNotification> notifications = sender.get();
                            assertThat(notifications).hasSize(2);
                            assertThat(notifications.get(0).message()).isEqualTo("1");
                            assertThat(notifications.get(1).message()).isEqualTo("2");
                        }
                );
    }
}
