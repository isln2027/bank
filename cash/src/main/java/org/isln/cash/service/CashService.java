package org.isln.cash.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;

import org.isln.account.model.BalanceUpdateDto;
import org.isln.cash.client.AccountClient;
import org.isln.cash.controller.CashAction;
import org.isln.cash.controller.CashActionRequest;
import org.isln.cash.exception.InsufficientFundsException;
import org.isln.cash.exception.InvalidCashAmount;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashService {
    private final AccountClient accountClient;
    private final NotificationService notificationService;
    private final MeterRegistry meterRegistry;

    @PreAuthorize("hasRole('USER') and #action.login == authentication.name")
    public void perform(CashActionRequest action) {
        CashAction actionType = action.action();
        String login = action.login();
        try {
            validate(action);
            Long delta;
            if (actionType == CashAction.DEPOSIT) {
                delta = action.amount();
            } else if (actionType == CashAction.WITHDRAW) {
                delta = -action.amount();
            } else {
                throw new IllegalArgumentException("Unknown action " + actionType);
            }
            accountClient.updateBalance(new BalanceUpdateDto().login(login).delta(delta));
        } catch (Exception e) {
            Counter.builder("cash_withdraw_failed")
                    .tag("login", login)
                    .register(meterRegistry)
                    .increment();
            throw e;
        }
        notificationService.sendCashActionNotification(login, actionType, action.amount());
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
