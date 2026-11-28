package org.isln.transfer.service;

import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;

import org.isln.transfer.client.AccountClient;
import org.isln.transfer.client.BalanceUpdateDto;
import org.isln.transfer.controller.TransferRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransferService {
    private final AccountClient accountClient;

    public void transfer(TransferRequest request) {
        validate(request);
        BigDecimal amount = request.getAmount();
        accountClient.updateBalance(new BalanceUpdateDto().setId(request.getFrom()).setDelta(amount.negate()));
        accountClient.updateBalance(new BalanceUpdateDto().setId(request.getTo()).setDelta(amount));
    }

    private void validate(TransferRequest request) {
        if (request.getFrom() == null || request.getTo() == null || request.getAmount() == null) {
            throw new IllegalArgumentException("All arguments are required");
        }
    }
}
