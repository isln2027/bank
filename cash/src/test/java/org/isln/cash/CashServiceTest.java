package org.isln.cash;

import java.math.BigDecimal;

import tools.jackson.databind.json.JsonMapper;

import org.isln.cash.client.account.AccountClient;
import org.isln.cash.client.account.BalanceUpdateDto;
import org.isln.cash.controller.CashAction;
import org.isln.cash.controller.CashActionRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
public class CashServiceTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AccountClient accountClient;

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    public void depositTest() throws Exception {
        ArgumentCaptor<BalanceUpdateDto> requestCaptor = ArgumentCaptor.forClass(BalanceUpdateDto.class);
        mockMvc.perform(
                post("/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                mapper.writeValueAsString(
                                        new CashActionRequest(1L, new BigDecimal(100), CashAction.DEPOSIT))
                        )
        ).andReturn();

        Mockito.verify(accountClient, times(1)).updateBalance(requestCaptor.capture());
        BalanceUpdateDto balanceUpdateDto = requestCaptor.getValue();
        assertThat(balanceUpdateDto.getId()).isEqualTo(1L);
        assertThat(balanceUpdateDto.getDelta()).isEqualByComparingTo(new BigDecimal(100));
    }

    @Test
    public void withdrawTest() throws Exception {
        ArgumentCaptor<BalanceUpdateDto> requestCaptor = ArgumentCaptor.forClass(BalanceUpdateDto.class);
        mockMvc.perform(
                post("/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                mapper.writeValueAsString(
                                        new CashActionRequest(1L, new BigDecimal(100), CashAction.WITHDRAW))
                        )
        ).andReturn();

        Mockito.verify(accountClient, times(1)).updateBalance(requestCaptor.capture());
        BalanceUpdateDto balanceUpdateDto = requestCaptor.getValue();
        assertThat(balanceUpdateDto.getId()).isEqualTo(1L);
        assertThat(balanceUpdateDto.getDelta()).isEqualByComparingTo(new BigDecimal(-100));
    }
}
