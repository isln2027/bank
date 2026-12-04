package org.isln.cash.contract;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

import org.isln.cash.controller.CashAction;
import org.isln.cash.exception.InsufficientFundsException;
import org.isln.cash.service.CashService;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
public abstract class BaseCashContractTest {
    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected CashService cashService;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);

        Mockito.doThrow(InsufficientFundsException.class)
                .when(cashService)
                .perform(
                        Mockito.argThat(
                                request -> request.action() == CashAction.WITHDRAW
                                        && request.amount() != null
                                        && request.amount() == 1000
                        )
                );
    }
}