package org.isln.bank.ui.service;

import org.springframework.stereotype.Service;

@Service
public class DummyUserDataService implements UserDataService {
    @Override
    public String getCurrentUser() {
        return "ananas";
    }
}
