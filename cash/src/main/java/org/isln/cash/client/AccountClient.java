package org.isln.cash.client;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class AccountClient {
    private final RestClient accountClient;
    public void updateBalance(BalanceUpdateDto balanceUpdate) {
        accountClient.put()
                .uri("/balance")
                .contentType(MediaType.APPLICATION_JSON)
                .body(balanceUpdate)
                .retrieve()
                .toBodilessEntity();
    }
}
