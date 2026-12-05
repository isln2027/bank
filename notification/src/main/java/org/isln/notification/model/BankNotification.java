package org.isln.notification.model;

public record BankNotification(String recipient, String type, String message) {
}
