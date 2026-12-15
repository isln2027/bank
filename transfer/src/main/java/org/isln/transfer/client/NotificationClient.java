package org.isln.transfer.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.account.model.BalanceUpdateDto;
import org.isln.notification.client.NotificationApi;
import org.isln.notification.model.BankEvent;
import org.isln.transfer.api.TransferApi;
import org.isln.transfer.exception.AccountNotFoundException;
import org.isln.transfer.exception.InsufficientFundsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationClient {
    private final NotificationApi notificationApi;

    public void sendTransferNotification(String from, String to, long amount) {
        try {
            notificationApi.notify(
                    new BankEvent()
                            .recipient(from)
                            .message(
                                    "совершен перевод на сумму %s пользователю %s".formatted(amount, to)
                            )
            );
        } catch (Exception e) {
            log.warn("Notification not sent", e);
        }
    }
}
