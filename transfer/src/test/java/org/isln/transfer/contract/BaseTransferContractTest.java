package org.isln.transfer.contract;

import java.math.BigDecimal;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

import org.isln.transfer.exception.InsufficientFundsException;
import org.isln.transfer.service.TransferService;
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
public abstract class BaseTransferContractTest {
    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected TransferService cashService;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);

        Mockito.doThrow(InsufficientFundsException.class)
                .when(cashService)
                .transfer(
                        Mockito.argThat(
                                r -> r.getAmount() != null
                                        && new BigDecimal(1000).compareTo(r.getAmount()) == 0)
                );
    }
}