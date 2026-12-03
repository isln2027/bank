package org.isln.bank.ui.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.isln.account.model.AccountDto;
import org.isln.account.model.PublicAccountDto;
import org.isln.bank.ui.controller.dto.CashAction;
import org.isln.bank.ui.exception.AccountServiceException;
import org.isln.bank.ui.exception.CashServiceException;
import org.isln.bank.ui.exception.TransferServiceException;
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
        try {
            return accountService.getByLogin(login);
        } catch (Exception e) {
            throw new AccountServiceException(e);
        }
    }

    public AccountDto getCurrentUser() {
        try {
            return accountService.getByLogin(userDataService.getCurrentUser());
        } catch (Exception e) {
            throw new AccountServiceException(e);
        }
    }

    public List<PublicAccountDto> findAll() {
        try {
            return accountService.findAll();
        } catch (Exception e) {
            throw new AccountServiceException(e);
        }
    }

    public void updateDetails(String name, LocalDate birthdate) {
        try {
            String login = userDataService.getCurrentUser();
            accountService.update(login, name, birthdate);
        } catch (Exception e) {
            throw new AccountServiceException(e);
        }
    }

    public void transfer(Long value, String to) {
        try {
            String from = userDataService.getCurrentUser();
            transferService.transfer(value, from, to);
        } catch (Exception e) {
            throw new TransferServiceException(e);
        }
    }

    public void editCash(long value, CashAction action) {
        try {
            String login = userDataService.getCurrentUser();
            cashService.editCash(login, value, action);
        } catch (Exception e) {
            throw new CashServiceException(e);
        }
    }
}
