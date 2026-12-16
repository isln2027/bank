package org.isln.cash.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.cash.controller.CashAction;
import org.isln.notification.dto.BankEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    @Autowired
    private final KafkaTemplate<String, BankEvent> kafkaTemplate;

    public void sendCashActionNotification(String login, CashAction action, long amount) {
        String message;
        if (action == CashAction.DEPOSIT) {
            message = "пополнение счета на " + amount;
        } else if (action == CashAction.WITHDRAW) {
            message = "снятие со счета " + amount;
        } else {
            log.warn("Unknown action type: {}", action);
            return;
        }
        kafkaTemplate.send(
                "notifications",
                new BankEvent().setRecipient(login).setMessage(message)
        );
    }
}
