package org.isln.transfer.controller;

import java.time.Instant;

import lombok.RequiredArgsConstructor;

import org.isln.transfer.api.TransferApi;
import org.isln.transfer.exception.AccountNotFoundException;
import org.isln.transfer.exception.InsufficientFundsException;
import org.isln.transfer.exception.InvalidAmountException;
import org.isln.transfer.model.TransferRequest;
import org.isln.transfer.service.TransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TransferController implements TransferApi {
    private final TransferService cashService;

    @Override
    public ResponseEntity<Void> transfer(TransferRequest request) {
        cashService.transfer(request);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Void> handle(AccountNotFoundException notFound) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Void> handle(InsufficientFundsException notFound) {
        return ResponseEntity.unprocessableContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> handle(InvalidAmountException invalidAmountException) {
        return ResponseEntity.badRequest().build();
    }
}

