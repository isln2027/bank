package org.isln.notification.controller;

import lombok.RequiredArgsConstructor;

import org.isln.notification.api.NotificationApi;
import org.isln.notification.model.BankEvent;
import org.isln.notification.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class NotificationController implements NotificationApi {
    private final NotificationService notificationService;

    @Override
    public ResponseEntity<Void> notify(BankEvent bankEvent) {
        notificationService.sendNotifications(bankEvent);
        return ResponseEntity.ok(null);
    }
}
