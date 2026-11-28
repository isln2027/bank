package org.isln.cash.contract;

import java.math.BigDecimal;

import feign.FeignException;
import io.restassured.module.mockmvc.RestAssuredMockMvc;

import org.isln.cash.CashService;
import org.isln.cash.controller.CashAction;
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

        Mockito.doThrow(FeignException.UnprocessableEntity.class)
                .when(cashService)
                .perform(
                        Mockito.argThat(
                                r -> r.action() == CashAction.WITHDRAW
                                        && r.amount() != null
                                        && new BigDecimal(1000).compareTo(r.amount()) == 0)
                );
    }
}