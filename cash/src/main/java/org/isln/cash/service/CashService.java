package org.isln.cash.service;

import lombok.RequiredArgsConstructor;

import org.isln.account.model.BalanceUpdateDto;
import org.isln.cash.client.AccountClient;
import org.isln.cash.controller.CashAction;
import org.isln.cash.controller.CashActionRequest;
import org.isln.cash.exception.InvalidCashAmount;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashService {
    private final AccountClient accountClient;
    private final NotificationService notificationService;

    @PreAuthorize("hasRole('USER') and #action.login == authentication.name")
    public void perform(CashActionRequest action) {
        validate(action);
        Long delta;
        CashAction actionType = action.action();
        if (actionType == CashAction.DEPOSIT) {
            delta = action.amount();
        } else if (actionType == CashAction.WITHDRAW) {
            delta = -action.amount();
        } else {
            throw new IllegalArgumentException("Unknown action " + actionType);
        }
        accountClient.updateBalance(new BalanceUpdateDto().login(action.login()).delta(delta));
        notificationService.sendCashActionNotification(action.login(), actionType, action.amount());
    }

    private void validate(CashActionRequest request) {
        if (request.action() == null || request.login() == null || request.amount() == null) {
            throw new IllegalArgumentException("All arguments are required");
        }
        if (request.amount() <= 0) {
            throw new InvalidCashAmount("Value must be positive");
        }
    }
}
