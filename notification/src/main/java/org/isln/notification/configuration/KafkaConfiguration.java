package org.isln.notification.configuration;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.CommonDelegatingErrorHandler;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfiguration {
    @Bean
    CommonErrorHandler commonErrorHandler(LoggingRecordRecoverer loggingRecordRecoverer) {
        return new DefaultErrorHandler(loggingRecordRecoverer);
    }
}