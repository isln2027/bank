package org.isln.transfer.controller;

import lombok.RequiredArgsConstructor;

import org.isln.transfer.exception.AccountNotFoundException;
import org.isln.transfer.exception.InsufficientFundsException;
import org.isln.transfer.service.TransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TransferController {
    private final TransferService cashService;
    @PostMapping("/")
    public void deposit(@RequestBody TransferRequest request) {
        cashService.transfer(request);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Void> handle(AccountNotFoundException notFound) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Void> handle(InsufficientFundsException notFound) {
        return ResponseEntity.unprocessableContent().build();
    }
}

