package org.isln.transfer.service;

import lombok.RequiredArgsConstructor;

import org.isln.account.model.BalanceUpdateDto;
import org.isln.transfer.client.AccountClient;
import org.isln.transfer.client.NotificationClient;
import org.isln.transfer.exception.InvalidAmountException;
import org.isln.transfer.model.TransferRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransferService {
    private final AccountClient accountClient;
    private final NotificationClient notificationClient;

    @PreAuthorize("hasRole('USER') and #request.from == authentication.name")
    public void transfer(TransferRequest request) {
        validate(request);
        Long amount = request.getAmount();
        String from = request.getFrom();
        String to = request.getTo();
        accountClient.updateBalance(new BalanceUpdateDto().login(from).delta(-amount));
        accountClient.updateBalance(new BalanceUpdateDto().login(to).delta(amount));
        notificationClient.sendTransferNotification(from, to, amount);
    }

    private void validate(TransferRequest request) {
        if (request.getFrom() == null || request.getTo() == null || request.getAmount() == null) {
            throw new IllegalArgumentException("All arguments are required");
        }
        if (request.getFrom().equals(request.getTo())) {
            throw new IllegalArgumentException("Transfer sender and recipient must be different");
        }
        if (request.getAmount() <= 0) {
            throw new InvalidAmountException("Transfer value must be positive");
        }
    }
}
