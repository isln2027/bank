package org.isln.contract;

import java.math.BigDecimal;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

import org.isln.AccountService;
import org.isln.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
public abstract class BaseAccountsContractTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected AccountService accountService;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);
        when(accountService.findById(123L)).thenReturn(
                new Account()
                        .setId(123L)
                        .setLogin("a_nanas")
                        .setFirstName("Ананасий")
                        .setSecondName("Абрикосов")
                        .setBalance(new BigDecimal(10000))
        );
    }
}