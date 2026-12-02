package org.isln.account.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.account.model.AccountUpdateDto;
import org.isln.notification.client.NotificationApi;
import org.isln.notification.model.BankEvent;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationApi api;

    public void notifyDetailsChanged(AccountUpdateDto dto) {
        try {
            api.notify(new BankEvent().message("изменились данные пользователя").recipient(dto.getLogin()));
        } catch (Exception e) {
            log.warn("Notification not sent", e);
        }
    }
}
