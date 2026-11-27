package org.isln.account.contract;

import java.math.BigDecimal;
import java.util.List;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

import org.isln.account.exception.InsufficientFundsException;
import org.isln.account.model.Account;
import org.isln.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
@EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class})
public abstract class BaseAccountsContractTest {
    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected AccountService accountService;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);
        when(accountService.getByLogin("a_nanas")).thenReturn(
                new Account()
                        .setId(123L)
                        .setLogin("a_nanas")
                        .setFirstName("Ананасий")
                        .setSecondName("Абрикосов")
                        .setBalance(new BigDecimal(10000))
        );
        when(accountService.findById(123L)).thenReturn(
                new Account()
                        .setId(123L)
                        .setLogin("a_nanas")
                        .setFirstName("Ананасий")
                        .setSecondName("Абрикосов")
                        .setBalance(new BigDecimal(10000))
        );
        when(accountService.findAll()).thenReturn(
                List.of(
                        new Account()
                                .setId(123L)
                                .setLogin("a_nanas")
                                .setFirstName("Ананасий")
                                .setSecondName("Абрикосов")
                                .setBalance(new BigDecimal(10000)),
                        new Account()
                                .setId(456L)
                                .setLogin("m_andarin")
                                .setFirstName("Апельсиний")
                                .setSecondName("Мандаринов")
                                .setBalance(new BigDecimal(20000))
                )
        );
        when(accountService.updateDetails(Mockito.any())
        ).thenReturn(
                new Account()
                        .setId(123L)
                        .setLogin("a_nanas")
                        .setFirstName("Арбузий")
                        .setSecondName("Абрикосович")
                        .setBalance(new BigDecimal(10000))
        );
        doThrow(InsufficientFundsException.class)
                .when(accountService).updateBalance(
                        Mockito.anyLong(),
                        argThat(delta -> delta.compareTo(new BigDecimal(0)) < 0)
                );
    }
}