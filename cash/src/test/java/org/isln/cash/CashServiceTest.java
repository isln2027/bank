package org.isln.cash;

import java.util.List;
import java.util.Map;

import tools.jackson.databind.json.JsonMapper;

import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.isln.account.model.BalanceUpdateDto;
import org.isln.cash.client.AccountClient;
import org.isln.cash.contract.KafkaTestConfiguration;
import org.isln.cash.controller.CashAction;
import org.isln.cash.controller.CashActionRequest;
import org.isln.notification.dto.BankEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Import(KafkaTestConfiguration.class)
public class CashServiceTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AccountClient accountClient;
    @MockitoBean
    private JwtDecoder jwtDecoder;
    @Autowired
    private MockProducer<String, BankEvent> mockProducer;

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    public void depositTest() throws Exception {
        ArgumentCaptor<BalanceUpdateDto> requestCaptor = ArgumentCaptor.forClass(BalanceUpdateDto.class);
        mockMvc.perform(
                post("/")
                        .with(jwtToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                mapper.writeValueAsString(
                                        new CashActionRequest("login", 100L, CashAction.DEPOSIT))
                        )
        ).andReturn();

        Mockito.verify(accountClient, times(1)).updateBalance(requestCaptor.capture());
        BalanceUpdateDto balanceUpdateDto = requestCaptor.getValue();
        assertThat(balanceUpdateDto.getLogin()).isEqualTo("login");
        assertThat(balanceUpdateDto.getDelta()).isEqualByComparingTo(100L);
        List<ProducerRecord<String, BankEvent>> history = mockProducer.history();
        assertThat(history).hasSize(1);
        BankEvent message = history.getFirst().value();
        assertThat(message.getRecipient()).isEqualTo("login");
        assertThat(message.getMessage()).isNotNull();
    }

    @Test
    public void withdrawTest() throws Exception {
        ArgumentCaptor<BalanceUpdateDto> requestCaptor = ArgumentCaptor.forClass(BalanceUpdateDto.class);
        mockMvc.perform(
                post("/")
                        .with(jwtToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                mapper.writeValueAsString(
                                        new CashActionRequest("login", 100L, CashAction.WITHDRAW))
                        )
        ).andReturn();

        Mockito.verify(accountClient, times(1)).updateBalance(requestCaptor.capture());
        BalanceUpdateDto balanceUpdateDto = requestCaptor.getValue();
        assertThat(balanceUpdateDto.getLogin()).isEqualTo("login");
        assertThat(balanceUpdateDto.getDelta()).isEqualTo(-100);
    }

    private static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor jwtToken() {
        return jwt().jwt(jwt -> jwt
                        .subject("login")
                        .claim("realm_access", Map.of("roles", List.of("USER"))))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }
}
