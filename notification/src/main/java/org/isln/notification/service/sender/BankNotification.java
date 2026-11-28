package org.isln.notification.service.sender;

public record BankNotification(String recipient, String eventType, String message, Long timestamp) {
}
