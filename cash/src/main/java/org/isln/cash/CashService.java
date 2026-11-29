package org.isln.cash;

import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;

import org.isln.account.model.BalanceUpdateDto;
import org.isln.cash.client.AccountClient;
import org.isln.cash.controller.CashAction;
import org.isln.cash.controller.CashActionRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashService {
    private final AccountClient accountClient;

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
        BalanceUpdateDto balanceUpdateDto = new BalanceUpdateDto();
        balanceUpdateDto.setId(action.id());
        balanceUpdateDto.setDelta(delta);
        accountClient.updateBalance(balanceUpdateDto);
    }

    private void validate(CashActionRequest request) {
        if (request.action() == null || request.id() == null || request.amount() == null) {
            throw new IllegalArgumentException("All arguments are required");
        }
    }
}
