package org.isln.account.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.isln.account.dto.AccountDto;
import org.isln.account.dto.AccountUpdateDto;
import org.isln.account.dto.BalanceUpdateDto;
import org.isln.account.dto.PublicAccountDto;
import org.isln.account.exception.AccountNotFoundException;
import org.isln.account.exception.InsufficientFundsException;
import org.isln.account.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final AccountMapper mapper;

    @GetMapping(path = "/accounts", params = "login")
    public AccountDto findByLogin(@RequestParam String login) {
        return mapper.map(accountService.getByLogin(login));
    }

    @GetMapping(path = "/accounts", params = "id")
    public AccountDto findById(@RequestParam Long id) {
        return mapper.map(accountService.findById(id));
    }

    @GetMapping("/accounts")
    public List<PublicAccountDto> findAccounts() {
        return accountService.findAll().stream().map(mapper::mapToPublic).toList();
    }

    @PutMapping("/accounts")
    public AccountDto updateDetails(@RequestBody AccountUpdateDto accountUpdate) {
        return mapper.map(accountService.updateDetails(accountUpdate));
    }

    @PutMapping("/accounts/balance")
    public void updateBalance(@RequestBody BalanceUpdateDto balanceUpdate) {
        accountService.updateBalance(balanceUpdate.getId(), balanceUpdate.getDelta());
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
