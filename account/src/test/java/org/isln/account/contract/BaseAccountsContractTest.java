package org.isln.account.contract;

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
                        .setBalance(10000L)
        );
        when(accountService.findById(123L)).thenReturn(
                new Account()
                        .setId(123L)
                        .setLogin("a_nanas")
                        .setFirstName("Ананасий")
                        .setSecondName("Абрикосов")
                        .setBalance(10000L)
        );
        when(accountService.findAll()).thenReturn(
                List.of(
                        new Account()
                                .setId(123L)
                                .setLogin("a_nanas")
                                .setFirstName("Ананасий")
                                .setSecondName("Абрикосов")
                                .setBalance(10000L),
                        new Account()
                                .setId(456L)
                                .setLogin("m_andarin")
                                .setFirstName("Апельсиний")
                                .setSecondName("Мандаринов")
                                .setBalance(20000L)
                )
        );
        when(accountService.updateDetails(Mockito.any())
        ).thenReturn(
                new Account()
                        .setId(123L)
                        .setLogin("a_nanas")
                        .setFirstName("Арбузий")
                        .setSecondName("Абрикосович")
                        .setBalance(10000L)
        );
        doThrow(InsufficientFundsException.class)
                .when(accountService).updateBalance(
                        Mockito.anyString(),
                        argThat(r -> r < 0)
                );
    }
}