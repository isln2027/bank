package org.isln.bank.ui.service;

import lombok.RequiredArgsConstructor;

import org.isln.bank.ui.controller.dto.CashAction;
import org.isln.cash.client.CashApi;
import org.isln.cash.model.CashActionRequest;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
@RequiredArgsConstructor
public class CashService {
    private final CashApi cashApi;

    void editCash(String login, long value, CashAction action) {
        cashApi.preform(new CashActionRequest().login(login).action(map(action)).amount(value));
    }

    private static CashActionRequest.ActionEnum map(CashAction action) {
        if (CashAction.GET == action) {
            return CashActionRequest.ActionEnum.WITHDRAW;
        } else if (CashAction.PUT == action) {
            return CashActionRequest.ActionEnum.DEPOSIT;
        } else {
            throw new IllegalArgumentException("Unknown action: " + action);
        }
    }
}
