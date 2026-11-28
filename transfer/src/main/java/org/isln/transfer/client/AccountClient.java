package org.isln.transfer.client;

import lombok.RequiredArgsConstructor;

import org.isln.transfer.exception.AccountNotFoundException;
import org.isln.transfer.exception.InsufficientFundsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class AccountClient {
    private final RestClient accountClient;
    public void updateBalance(BalanceUpdateDto balanceUpdate) {
        HttpStatusCode code = accountClient.put()
                .uri("/balance")
                .contentType(MediaType.APPLICATION_JSON)
                .body(balanceUpdate)
                .retrieve()
                .toBodilessEntity()
                .getStatusCode();
        validate(code);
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
