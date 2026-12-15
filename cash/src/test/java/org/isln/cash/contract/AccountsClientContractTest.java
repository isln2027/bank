package org.isln.cash.contract;

import java.math.BigDecimal;

import org.assertj.core.api.Assertions;
import org.isln.account.model.BalanceUpdateDto;
import org.isln.cash.client.AccountClient;
import org.isln.cash.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("contract-test")
@AutoConfigureStubRunner(
        ids = "org.isln:account:0.0.1-SNAPSHOT:stubs:8085",
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
class AccountsClientContractTest {
    @Autowired
    private AccountClient accountsClient;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void balanceUpdatedSuccessfully() {
        Assertions.assertThatCode(
                () -> accountsClient.updateBalance(new BalanceUpdateDto().login("login").delta(100L))
        ).doesNotThrowAnyException();
    }

    @Test
    void balanceUpdateFailed() {
        Assertions.assertThatThrownBy(
                () -> accountsClient.updateBalance(new BalanceUpdateDto().login("login").delta(-1000L))
        ).isInstanceOf(InsufficientFundsException.class);
    }
}