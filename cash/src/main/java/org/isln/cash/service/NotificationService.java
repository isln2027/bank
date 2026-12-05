package org.isln.cash.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.cash.controller.CashAction;
import org.isln.notification.client.NotificationApi;
import org.isln.notification.model.BankEvent;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationApi api;

    public void sendCashActionNotification(String login, CashAction action, long amount) {
        try {
            String message;
            if (action == CashAction.DEPOSIT) {
                message = "пополнение счета на "+ amount;
            } else if (action == CashAction.WITHDRAW) {
                message = "снятие со счета "+ amount;
            } else {
                log.warn("Unknown action type: {}", action);
                return;
            }
            api.notify(new BankEvent().recipient(login).message(message));
        } catch (Exception e) {
//            log.warn("Notification not sent", e);
        }
    }
}
