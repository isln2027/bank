package org.isln.transfer.client;

import lombok.RequiredArgsConstructor;

import org.isln.account.client.AccountsApi;
import org.isln.account.model.BalanceUpdateDto;
import org.isln.transfer.exception.AccountNotFoundException;
import org.isln.transfer.exception.InsufficientFundsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountClient {
    private final AccountsApi accountsApi;

    public void updateBalance(BalanceUpdateDto balanceUpdate) {
        ResponseEntity<Void> response = accountsApi.updateAccountBalanceWithHttpInfo(balanceUpdate);
        validate(response.getStatusCode());
    }

    private void validate(HttpStatusCode code) {
        if (code.is2xxSuccessful()) {
            return;
        }
        if (code.isSameCodeAs(HttpStatus.NOT_FOUND)) {
            throw new AccountNotFoundException("Account not found");
        } else if (code.isSameCodeAs(HttpStatus.UNPROCESSABLE_CONTENT)) {
            throw new InsufficientFundsException();
        }
    }
}
