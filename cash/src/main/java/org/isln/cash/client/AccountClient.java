package org.isln.cash.client;

import lombok.RequiredArgsConstructor;

import org.isln.account.client.AccountsApi;
import org.isln.account.model.BalanceUpdateDto;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class AccountClient {
    private final AccountsApi accountsApi;
    public void updateBalance(BalanceUpdateDto balanceUpdateDto) {
        accountsApi.updateAccountBalance(balanceUpdateDto);
    }
}
