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
        // Обработчик, который делает 10 попыток переполучения сообщения перед помещением в DLQ.
        DefaultErrorHandler defaultErrorHandler = new DefaultErrorHandler(loggingRecordRecoverer);

        // Обработчик, который отправляет сообщение в DLQ сразу (без попыток).
        DefaultErrorHandler deadLetterQueueErrorHandler = new DefaultErrorHandler(loggingRecordRecoverer, new FixedBackOff(0, 0));

        // Обработчик, который делегирует в deadLetterQueueErrorHandler в случае IllegalArgumentException
        CommonDelegatingErrorHandler errorHandler = new CommonDelegatingErrorHandler(defaultErrorHandler);
        errorHandler.setErrorHandlers(Map.of(IllegalArgumentException.class, deadLetterQueueErrorHandler));

        return errorHandler;
    }

}