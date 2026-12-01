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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AccountController implements AccountsApi {
    private final AccountService accountService;
    private final AccountMapper mapper;

    @GetMapping(path = "/accounts/find")
    public ResponseEntity<AccountDto> getAccountByLogin(@RequestParam String login) {
        return ResponseEntity.ok(mapper.map(accountService.getByLogin(login)));
    }

    @GetMapping(path = "/accounts/{id}")
    public ResponseEntity<AccountDto> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.map(accountService.findById(id)));
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<PublicAccountDto>> getAccounts() {
        return ResponseEntity.ok(accountService.findAll().stream().map(mapper::mapToPublic).toList());
    }

    @PutMapping("/accounts")
    public ResponseEntity<AccountDto> updateAccountDetails(@RequestBody AccountUpdateDto accountUpdate) {
        return ResponseEntity.ok(mapper.map(accountService.updateDetails(accountUpdate)));
    }

    @PutMapping("/accounts/balance")
    public ResponseEntity<Void> updateAccountBalance(@RequestBody BalanceUpdateDto balanceUpdate) {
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
