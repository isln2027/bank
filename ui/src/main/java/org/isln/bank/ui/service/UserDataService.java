package org.isln.bank.ui.service;

import org.isln.account.model.AccountDto;
import org.springframework.stereotype.Service;

@Service
public class UserDataService {
    public AccountDto getCurrentUser() {
        return new AccountDto().id(1L).birthdate(100000000L).login("my-login").balance(1000L);
    }
}
