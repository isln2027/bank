package org.isln.controller;

import lombok.RequiredArgsConstructor;

import org.isln.AccountService;
import org.isln.dto.AccountDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final AccountMapper mapper;

    @GetMapping("/accounts/{id}")
    public AccountDto findByLogin(@PathVariable Long id) {
        return mapper.map(accountService.findById(id));
    }
}
