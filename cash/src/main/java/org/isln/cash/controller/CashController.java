package org.isln.cash.controller;

import lombok.RequiredArgsConstructor;

import org.isln.cash.exception.AccountNotFoundException;
import org.isln.cash.exception.InsufficientFundsException;
import org.isln.cash.exception.InvalidCashAmount;
import org.isln.cash.service.CashService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CashController {
    private final CashService cashService;
    @PostMapping("/")
    public void deposit(@RequestBody CashActionRequest action) {
        cashService.perform(action);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Void> handle(AccountNotFoundException notFound) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Void> handle(InsufficientFundsException notFound) {
        return ResponseEntity.unprocessableContent().build();
    }

    @ExceptionHandler(InvalidCashAmount.class)
    public ResponseEntity<Void> handle(InvalidCashAmount invalidCashAmount) {
        return ResponseEntity.badRequest().build();
    }
}

