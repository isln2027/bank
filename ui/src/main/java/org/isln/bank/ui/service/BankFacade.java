package org.isln.bank.ui.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.isln.account.model.AccountDto;
import org.isln.account.model.PublicAccountDto;
import org.isln.bank.ui.controller.dto.CashAction;
import org.isln.bank.ui.service.user.UserDataService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BankFacade {
    private final AccountService accountService;
    private final TransferService transferService;
    private final CashService cashService;
    private final UserDataService userDataService;

    public AccountDto getByLogin(String login) {
        return accountService.getByLogin(login);
    }

    public AccountDto getCurrentUser() {
        return accountService.getByLogin(userDataService.getCurrentUser());
    }

    public List<PublicAccountDto> findAll() {
        return accountService.findAll();
    }

    public AccountDto updateDetails(String name, LocalDate birthdate) {
        String login = userDataService.getCurrentUser();
        accountService.update(login, name, birthdate);
        return accountService.getByLogin(login);
    }

    public AccountDto transfer(Long value, String to) {
        String from = userDataService.getCurrentUser();
        transferService.transfer(value, from, to);
        return getCurrentUser();
    }

    public AccountDto editCash(long value, CashAction action) {
        String login = userDataService.getCurrentUser();
        cashService.editCash(login, value, action);
        return getCurrentUser();
    }
}
