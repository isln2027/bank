package org.isln.cash.controller;

import javax.security.auth.login.AccountNotFoundException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

import org.isln.cash.CashService;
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

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Void> handle(FeignException.NotFound notFound) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(FeignException.UnprocessableEntity.class)
    public ResponseEntity<Void> handle(FeignException.UnprocessableEntity notFound) {
        return ResponseEntity.unprocessableContent().build();
    }
}

