package org.isln.transfer;

import java.util.List;
import java.util.Map;

import tools.jackson.databind.json.JsonMapper;

import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.isln.account.model.BalanceUpdateDto;
import org.isln.notification.dto.BankEvent;
import org.isln.transfer.client.AccountClient;
import org.isln.transfer.model.TransferRequest;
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
public class TransferServiceTest {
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
    public void transferTest() throws Exception {
        ArgumentCaptor<BalanceUpdateDto> requestCaptor = ArgumentCaptor.forClass(BalanceUpdateDto.class);
        mockMvc.perform(
                post("/")
                        .with(jwtToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                mapper.writeValueAsString(
                                        new TransferRequest().from("login").to("another").amount(100L)
                                )
                        )
        ).andReturn();

        Mockito.verify(accountClient, times(2)).updateBalance(requestCaptor.capture());
        List<BalanceUpdateDto> balanceUpdates = requestCaptor.getAllValues();
        assertThat(balanceUpdates).hasSize(2);
        BalanceUpdateDto withdraw = balanceUpdates.getFirst();
        assertThat(withdraw.getLogin()).isEqualTo("login");
        assertThat(withdraw.getDelta()).isEqualByComparingTo(-100L);
        BalanceUpdateDto deposit = balanceUpdates.get(1);
        assertThat(deposit.getLogin()).isEqualTo("another");
        assertThat(deposit.getDelta()).isEqualByComparingTo(100L);

        List<ProducerRecord<String, BankEvent>> history = mockProducer.history();
        assertThat(history).hasSize(1);
        BankEvent message = history.getFirst().value();
        assertThat(message.getRecipient()).isEqualTo("login");
        assertThat(message.getMessage()).isNotNull();
    }

    private static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor jwtToken() {
        return jwt().jwt(jwt -> jwt
                        .subject("login")
                        .claim("realm_access", Map.of("roles", List.of("USER"))))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }
}
