package org.isln.cash.client.account;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "accountClient")
public interface AccountClient {
    @PutMapping("/accounts/balance")
    void updateBalance(BalanceUpdateDto balanceUpdate);
}
