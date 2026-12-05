package org.isln.account.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.isln.account.api.AccountsApi;
import org.isln.account.exception.AccountNotFoundException;
import org.isln.account.exception.InsufficientFundsException;
import org.isln.account.model.AccountDto;
import org.isln.account.model.AccountUpdateDto;
import org.isln.account.model.BalanceUpdateDto;
import org.isln.account.model.PublicAccountDto;
import org.isln.account.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AccountController implements AccountsApi {
    private final AccountService accountService;
    private final AccountMapper mapper;

    @Override
    public ResponseEntity<AccountDto> getAccountByLogin(String login) {
        return ResponseEntity.ok(mapper.map(accountService.getByLogin(login)));
    }

    @Override
    public ResponseEntity<List<PublicAccountDto>> getAccounts() {
        return ResponseEntity.ok(accountService.findAll().stream().map(mapper::mapToPublic).toList());
    }

    @Override
    public ResponseEntity<AccountDto> updateAccountDetails(AccountUpdateDto accountUpdate) {
        return ResponseEntity.ok(mapper.map(accountService.updateDetails(accountUpdate)));
    }

    @Override
    public ResponseEntity<Void> updateAccountBalance(BalanceUpdateDto balanceUpdate) {
        accountService.updateBalance(balanceUpdate.getLogin(), balanceUpdate.getDelta());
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
}
