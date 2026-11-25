package org.isln;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.model.Account;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {
    public Account findByLogin(String findByLogin) {
        return null;
    }

    public List<Account> findAll() {
        return null;
    }

    public Account update(Account update) {
        return null;
    }
}
