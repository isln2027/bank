package org.isln.bank.ui.config;

import java.util.Map;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HeaderWriterLogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter;

import static org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter.Directive.ALL;

@Configuration
@Profile("prod")
@RequiredArgsConstructor
public class SecurityConfiguration {
    private final String authProvider = "keycloak";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, LogoutSuccessHandler logoutSuccessHandler) {
        http.authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers("/", "/css/**").permitAll()
                                .requestMatchers("/actuator/**").permitAll()
                                .anyRequest().authenticated()
                )
                .oauth2Login(Customizer.withDefaults())
                .logout(
                        logout -> logout
                                .logoutSuccessUrl("/")
                                .logoutSuccessHandler(logoutSuccessHandler)
                                .addLogoutHandler(new HeaderWriterLogoutHandler(new ClearSiteDataHeaderWriter(ALL)))
                                .permitAll()
                );
        return http.build();
    }

    @Bean
    @Profile("!prod")
    public SecurityFilterChain devSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .logout(
                        logout -> logout
                                .logoutSuccessUrl("/")
                                .permitAll()
                );
        return http.build();
    }

    @Bean
    @Profile("prod")
    @Primary
    public ClientRegistrationRepository clientRegistrationRepository(
            @Value("${app.keycloak.issuer}") String issuer,
            @Value("${app.keycloak.internal-realm-url}") String internalRealmUrl,
            @Value("${app.keycloak.client-id}") String clientId,
            @Value("${app.keycloak.client-secret}") String clientSecret,
            @Value("${app.keycloak.redirect-uri}") String redirectUri) {

        String publicProtocolUrl = issuer + "/protocol/openid-connect";
        String internalProtocolUrl =
                internalRealmUrl + "/protocol/openid-connect";

        ClientRegistration registration =
                ClientRegistration.withRegistrationId("keycloak")
                        .clientId(clientId)
                        .clientSecret(clientSecret)
                        .clientAuthenticationMethod(
                                ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                        .authorizationGrantType(
                                AuthorizationGrantType.AUTHORIZATION_CODE)
                        .redirectUri(redirectUri)
                        .scope("openid", "profile", "email")
                        .issuerUri(issuer)
                        .authorizationUri(publicProtocolUrl + "/auth")
                        .tokenUri(internalProtocolUrl + "/token")
                        .jwkSetUri(internalProtocolUrl + "/certs")
                        .userInfoUri(internalProtocolUrl + "/userinfo")
                        .userNameAttributeName(IdTokenClaimNames.SUB)
                        .clientName("Keycloak")
                        .providerConfigurationMetadata(Map.of(
                                "issuer", issuer,
                                "end_session_endpoint", publicProtocolUrl + "/logout"
                        ))
                        .build();

        return new InMemoryClientRegistrationRepository(registration);
    }

    @Bean
    public OAuth2ClientHttpRequestInterceptor accessTokenHeaderInterceptor(
            OAuth2AuthorizedClientManager authorizedClientManager
    ) {
        OAuth2ClientHttpRequestInterceptor interceptor =
                new OAuth2ClientHttpRequestInterceptor(authorizedClientManager);
        interceptor.setClientRegistrationIdResolver(request -> authProvider);
        return interceptor;
    }

    @Bean
    public LogoutSuccessHandler oidcLogoutSuccessHandler(ClientRegistrationRepository clientRegistrationRepository) {
        return new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
    }
}