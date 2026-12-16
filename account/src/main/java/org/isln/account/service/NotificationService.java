package org.isln.account.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.account.model.AccountUpdateDto;
import org.isln.notification.dto.BankEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final KafkaTemplate<String, BankEvent> notificationTemplate;

    public void notifyDetailsChanged(AccountUpdateDto dto) {
        notificationTemplate.send(
                "notifications",
                new BankEvent()
                        .setRecipient(dto.getLogin())
                        .setMessage("изменились данные пользователя")
        );
    }

    @Scheduled(fixedDelay = 1000)
    public void ping() {
        notifyDetailsChanged(new AccountUpdateDto().login("ping"));
    }
}
