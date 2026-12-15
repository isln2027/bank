package org.isln.account.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.account.model.AccountUpdateDto;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    public void notifyDetailsChanged(AccountUpdateDto dto) {
        // todo implement
    }
}
