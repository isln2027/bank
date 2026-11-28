package org.isln.cash;

import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;

import org.isln.cash.client.account.AccountClient;
import org.isln.cash.client.account.BalanceUpdateDto;
import org.isln.cash.controller.CashAction;
import org.isln.cash.controller.CashActionRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashService {
    private final AccountClient accountClient;

    public void perform(CashActionRequest action) {
        BigDecimal delta;
        CashAction actionType = action.action();
        if (actionType == CashAction.DEPOSIT) {
            delta = action.amount();
        } else if (actionType == CashAction.WITHDRAW) {
            delta = action.amount().negate();
        } else {
            throw new IllegalArgumentException("Unknown action " + actionType);
        }
        accountClient.updateBalance(new BalanceUpdateDto().setId(action.id()).setDelta(delta));
    }

    private void validate(CashActionRequest request) {
        if (request.action() == null || request.id() == null || request.amount() == null) {
            throw new IllegalArgumentException("All arguments are required");
        }
    }
}
