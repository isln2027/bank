package org.isln.account.integration;

import org.isln.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ImportTestcontainers(PostgresContainer.class)
public class AccountTest {
    @Autowired
    private AccountRepository repository;
    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    public void cleanup() {
        repository.deleteAll();
    }

    @Test
    public void accountCreatedIfNotExistsTest() throws Exception {
        mockMvc.perform(get("/accounts/find").queryParam("login", "my_login").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.login").value("my_login"))
                .andExpect(jsonPath("$.balance").value("0"));

    }

    @Test
    public void accountNotCreatedIfExistsTest() throws Exception {
        mockMvc.perform(
                        get("/accounts/find")
                                .queryParam("login", "my_login")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk());

        mockMvc.perform(
                        get("/accounts/find")
                                .queryParam("login", "my_login")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("my_login"));
        mockMvc.perform(get("/accounts").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
