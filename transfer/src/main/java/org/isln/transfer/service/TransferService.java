package org.isln.transfer.service;

import lombok.RequiredArgsConstructor;

import org.isln.account.model.BalanceUpdateDto;
import org.isln.transfer.client.AccountClient;
import org.isln.transfer.model.TransferRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransferService {
    private final AccountClient accountClient;

    public void transfer(TransferRequest request) {
        validate(request);
        Long amount = request.getAmount();
        accountClient.updateBalance(new BalanceUpdateDto().login(request.getFrom()).delta(-amount));
        accountClient.updateBalance(new BalanceUpdateDto().login(request.getTo()).delta(amount));
    }

    private void validate(TransferRequest request) {
        if (request.getFrom() == null || request.getTo() == null || request.getAmount() == null) {
            throw new IllegalArgumentException("All arguments are required");
        }
    }
}
