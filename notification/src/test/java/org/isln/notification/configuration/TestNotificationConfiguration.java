package org.isln.notification.configuration;

import org.isln.notification.service.sender.NotificationSender;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TestNotificationConfiguration {
    @Bean
    public EventStorageNotificationSender getTestSender() {
        return new EventStorageNotificationSender();
    }
//
//    @Bean
//    public NotificationSender getTestSender(EventStorageNotificationSender sender) {
//        return sender;
//    }
}
