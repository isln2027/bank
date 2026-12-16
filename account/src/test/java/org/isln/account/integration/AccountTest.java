package org.isln.account.integration;

import java.util.List;
import java.util.Map;

import tools.jackson.databind.json.JsonMapper;

import org.apache.kafka.clients.producer.MockProducer;
import org.hamcrest.Matchers;
import org.isln.account.KafkaTestConfiguration;
import org.isln.account.model.AccountUpdateDto;
import org.isln.account.repository.AccountRepository;
import org.isln.notification.dto.BankEvent;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ImportTestcontainers(PostgresContainer.class)
@Import(KafkaTestConfiguration.class)
public class AccountTest {
    @Autowired
    private MockProducer<String, BankEvent> mockProducer;
    @Autowired
    private AccountRepository repository;
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private JwtDecoder jwtDecoder;
    @Autowired
    private JsonMapper mapper;

    @BeforeEach
    public void cleanup() {
        repository.deleteAll();
    }

    @Test
    public void accountCreatedIfNotExistsTest() throws Exception {
        mockMvc.perform(get("/accounts/my_login").with(jwtToken()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.login").value("my_login"))
                .andExpect(jsonPath("$.balance").value("0"));

    }

    @Test
    @WithMockUser("my_login")
    public void accountNotCreatedIfExistsTest() throws Exception {
        mockMvc.perform(get("/accounts/my_login").with(jwtToken()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        mockMvc.perform(get("/accounts/my_login").with(jwtToken()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("my_login"));
        mockMvc.perform(get("/accounts").with(jwtToken()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @WithMockUser("my_login")
    public void detailsUpdatedTest() throws Exception {
        mockMvc.perform(get("/accounts/my_login").with(jwtToken()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        String name = "abrikos";
        String login = "my_login";
        mockMvc.perform(
                        put("/accounts")
                                .with(jwtToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        mapper.writeValueAsString(
                                                new AccountUpdateDto()
                                                        .login(login)
                                                        .firstName(name)
                                                        .birthdate(1L)
                                        )
                                )
                )
                .andExpect(status().isOk());

        mockMvc.perform(get("/accounts/my_login").with(jwtToken()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(name))
                .andExpect(jsonPath("$.birthdate").value(1L));

        BankEvent sentEvent = mockProducer.history().get(0).value();
        assertThat(sentEvent.getRecipient()).isEqualTo(login);
        assertThat(sentEvent.getMessage()).isNotNull();
    }

    private static SecurityMockMvcRequestPostProcessors.@NotNull JwtRequestPostProcessor jwtToken() {
        return jwt().jwt(jwt -> jwt
                        .subject("my_login")
                        .claim("realm_access", Map.of("roles", List.of("USER"))))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }
}
