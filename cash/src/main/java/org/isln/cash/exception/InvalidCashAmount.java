package org.isln.cash.exception;

public class InvalidCashAmount extends RuntimeException {
    public InvalidCashAmount(String message) {
        super(message);
    }
}
