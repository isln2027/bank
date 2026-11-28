package org.isln.cash.contract;

import java.math.BigDecimal;

import feign.FeignException;

import org.assertj.core.api.Assertions;
import org.isln.cash.client.AccountClient;
import org.isln.cash.client.BalanceUpdateDto;
import org.isln.cash.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("contract-test")
@AutoConfigureStubRunner(
        ids = "org.isln:account:0.0.1-SNAPSHOT:stubs:8085",
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
class AccountsClientContractTest {
    @Autowired
    private AccountClient accountsClient;

    @Test
    void balanceUpdatedSuccessfully() {
        Assertions.assertThatCode(
                () -> accountsClient.updateBalance(new BalanceUpdateDto().setId(123L).setDelta(new BigDecimal(100)))
        ).doesNotThrowAnyException();
    }

    @Test
    void balanceUpdateFailed() {
        Assertions.assertThatThrownBy(
                () -> accountsClient.updateBalance(new BalanceUpdateDto().setId(123L).setDelta(new BigDecimal(-1000)))
        ).isInstanceOf(InsufficientFundsException.class);
    }
}