package org.isln.transfer;

import java.math.BigDecimal;
import java.util.List;

import tools.jackson.databind.json.JsonMapper;

import org.isln.transfer.client.AccountClient;
import org.isln.transfer.client.BalanceUpdateDto;
import org.isln.transfer.controller.TransferRequest;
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
public class TransferServiceTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AccountClient accountClient;

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    public void transferTest() throws Exception {
        ArgumentCaptor<BalanceUpdateDto> requestCaptor = ArgumentCaptor.forClass(BalanceUpdateDto.class);
        mockMvc.perform(
                post("/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                mapper.writeValueAsString(
                                        new TransferRequest().setFrom(1L).setTo(2L).setAmount(new BigDecimal(100))
                                )
                        )
        ).andReturn();

        Mockito.verify(accountClient, times(2)).updateBalance(requestCaptor.capture());
        List<BalanceUpdateDto> balanceUpdates = requestCaptor.getAllValues();
        assertThat(balanceUpdates).hasSize(2);
        BalanceUpdateDto withdraw = balanceUpdates.getFirst();
        assertThat(withdraw.getId()).isEqualTo(1L);
        assertThat(withdraw.getDelta()).isEqualByComparingTo(new BigDecimal(-100));
        BalanceUpdateDto deposit = balanceUpdates.get(1);
        assertThat(deposit.getId()).isEqualTo(2L);
        assertThat(deposit.getDelta()).isEqualByComparingTo(new BigDecimal(100));
    }
}
