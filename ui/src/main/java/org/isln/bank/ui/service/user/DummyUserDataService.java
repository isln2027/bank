package org.isln.bank.ui.service.user;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!prod")
public class DummyUserDataService implements UserDataService {
    @Override
    public String getCurrentUser() {
        return "ananas";
    }
}
