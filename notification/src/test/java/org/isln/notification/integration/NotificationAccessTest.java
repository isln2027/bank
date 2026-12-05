package org.isln.notification.integration;

import java.util.List;
import java.util.Map;

import tools.jackson.databind.json.JsonMapper;

import org.isln.notification.model.BankEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class NotificationAccessTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JsonMapper mapper;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    public void UuerCannotSendNotificationsTest() throws Exception {
        mockMvc.perform(
                        post("/notify")
                                .contentType(MediaType.APPLICATION_JSON)
                                .with(userJwtToken())
                                .content(mapper.writeValueAsString(new BankEvent().message("AAA").recipient("login")))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    public void serviceCanSendNotificationsTest() throws Exception {
        mockMvc.perform(
                        post("/notify")
                                .contentType(MediaType.APPLICATION_JSON)
                                .with(serviceJwtToken())
                                .content(mapper.writeValueAsString(new BankEvent().message("AAA").recipient("login")))
                )
                .andExpect(status().isOk());
    }

    private static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor userJwtToken() {
        return jwt().jwt(jwt -> jwt
                        .subject("login")
                        .claim("realm_access", Map.of("roles", List.of("USER"))))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    private static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor serviceJwtToken() {
        return jwt().jwt(jwt -> jwt
                        .subject("login")
                        .claim("realm_access", Map.of("roles", List.of("NOTIFY", "ANOTHER"))))
                .authorities(new SimpleGrantedAuthority("ROLE_NOTIFY"), new SimpleGrantedAuthority("ROLE_ANOTHER"));
    }
}
