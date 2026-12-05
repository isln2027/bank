package org.isln.account.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.account.exception.AccountNotFoundException;
import org.isln.account.model.Account;
import org.isln.account.model.AccountUpdateDto;
import org.isln.account.repository.AccountRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository repository;
    private final NotificationService notificationService;

    @PreAuthorize("hasRole('USER') and #login == authentication.name")
    public Account getByLogin(String login) {
        return repository.findByLogin(login).orElseGet(() -> repository.save(new Account().setLogin(login)));
    }

    @PreAuthorize("hasRole('USER')")
    public List<Account> findAll() {
        return repository.findAll();
    }

    @Transactional
    @PreAuthorize("hasRole('BALANCE_WRITE')")
    public void updateBalance(String login, Long delta) {
        Account account = getByLogin(login);
        account.updateBalance(delta);
    }

    @Transactional
    @PreAuthorize("hasRole('USER') and #update.login == authentication.name")
    public Account updateDetails(AccountUpdateDto update) {
        String login = update.getLogin();
        if (login == null) {
            throw new IllegalArgumentException("Login must be provided for update operation");
        }
        Account account = repository.findByLogin(login).orElseThrow(() -> new AccountNotFoundException(login));
        account.setFirstName(update.getFirstName());
        account.setSecondName(update.getSecondName());
        account.setBirthdate(update.getBirthdate());
        notificationService.notifyDetailsChanged(update);
        return account;
    }
}
