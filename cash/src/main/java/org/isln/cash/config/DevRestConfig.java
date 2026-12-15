package org.isln.cash.config;

import org.isln.account.client.AccountsApi;
import org.isln.cash.exception.InsufficientFundsException;
import org.isln.notification.client.NotificationApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.client.RestClient;

@Profile("!prod")
@Configuration
public class DevRestConfig {
    @Value("${account.api.path}")
    private String accountApiBasePath;
    @Value("${notification.api.path}")
    private String notificationApiPath;

    @Bean
    @Primary
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder().defaultHeader("Authorization", "Bearer auth_token");
    }

    @Bean
    public AccountsApi accountsApi(RestClient.Builder builder) {
        return new AccountsApi(
                new org.isln.account.ApiClient(
                        builder.clone()
                                .baseUrl(accountApiBasePath)
                                .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                                .build()
                )
        );
    }

    @Bean
    public NotificationApi notificationApi(RestClient.Builder builder) {
        return new NotificationApi(
                new org.isln.notification.ApiClient(
                        builder.clone()
                                .baseUrl(notificationApiPath).build()
                )
        );
    }

    private static RestClient.ResponseSpec.ErrorHandler accountCodeHandler() {
        return (request, response) -> {
            HttpStatusCode statusCode = response.getStatusCode();
            if (statusCode.isSameCodeAs(HttpStatus.UNPROCESSABLE_CONTENT)) {
                throw new InsufficientFundsException();
            }
        };
    }
}