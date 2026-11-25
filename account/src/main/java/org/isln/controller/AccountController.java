package org.isln.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.isln.AccountService;
import org.isln.dto.AccountDto;
import org.isln.dto.AccountUpdateDto;
import org.isln.dto.PublicAccountDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final AccountMapper mapper;

    @GetMapping("/accounts/{login}")
    public AccountDto findByLogin(@PathVariable String login) {
        return mapper.map(accountService.findByLogin(login));
    }

    @GetMapping("/accounts")
    public List<PublicAccountDto> findAccounts() {
        return accountService.findAll().stream().map(mapper::mapToPublic).toList();
    }

    @PutMapping("/accounts")
    public AccountDto update(@RequestBody AccountUpdateDto accountUpdate) {
        return mapper.map(accountService.update(mapper.map(accountUpdate)));
    }
}
