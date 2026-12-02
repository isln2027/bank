package org.isln.notification.service.sender;

public record BankNotification(String recipient, String message, Long timestamp) {
}
