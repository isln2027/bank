package org.isln.bank.ui.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.isln.account.model.AccountDto;
import org.isln.account.model.AccountUpdateDto;
import org.isln.account.model.PublicAccountDto;
import org.isln.bank.ui.controller.dto.CashAction;
import org.isln.cash.model.CashActionRequest;
import org.isln.transfer.model.TransferRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BankFacade {
    private final AccountService accountService;
    private final TransferService transferService;
    private final CashService cashService;

    public AccountDto getByLogin(String login) {
        return accountService.getByLogin(login);
    }

    public List<PublicAccountDto> findAll() {
        return accountService.findAll();
    }

    void setNameAndBirthdate(String login, String name, LocalDate birthdate) {
        accountService.update(login, name, birthdate);
    }

    public void transfer(Long value, String from, String to) {
        transferService.transfer(value, from, to);
    }

    void editCash(String login, long value, CashAction action) {
        cashService.editCash(login, value, action);
    }
}
