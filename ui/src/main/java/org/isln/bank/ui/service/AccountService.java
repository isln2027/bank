package org.isln.bank.ui.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.isln.account.client.AccountsApi;
import org.isln.account.model.AccountDto;
import org.isln.account.model.AccountUpdateDto;
import org.isln.account.model.PublicAccountDto;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final ZoneId zone = ZoneId.of("Europe/Moscow");
    private final AccountsApi accountsApi;

    public AccountDto getByLogin(String login) {
        return accountsApi.getAccountByLogin(login);
    }

    public List<PublicAccountDto> findAll() {
        return accountsApi.getAccounts();
    }

    void update(String string, String name, LocalDate birthdate) {
        accountsApi.updateAccountDetails(
                new AccountUpdateDto()
                        .login(string)
                        .firstName(name)
                        .birthdate(birthdate.atStartOfDay(zone).toInstant().toEpochMilli())
        );
    }
}
