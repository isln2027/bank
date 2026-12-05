package org.isln.transfer.config;

import org.isln.account.client.AccountsApi;
import org.isln.notification.client.NotificationApi;
import org.isln.transfer.exception.AccountNotFoundException;
import org.isln.transfer.exception.InsufficientFundsException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;

@Profile("prod")
@Configuration
@RefreshScope
public class RestConfig {
    @Value("${account.api.path}")
    private String accountApiBasePath;
    @Value("${notification.api.path}")
    private String notificationApiPath;

    @Bean
    @LoadBalanced
    @Scope("prototype")
    @Primary
    public RestClient.Builder loadBalancedRestClientBuilder(OAuth2AuthorizedClientManager authorizedClientManager) {
        OAuth2ClientHttpRequestInterceptor oauth2Interceptor =
                new OAuth2ClientHttpRequestInterceptor(authorizedClientManager);
        oauth2Interceptor.setClientRegistrationIdResolver(request -> "transfer-client");
        return RestClient.builder().requestInterceptor(oauth2Interceptor);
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
                new org.isln.notification.ApiClient(builder.clone().baseUrl(notificationApiPath).build())
        );
    }

    @Bean
    @Profile("prod")
    public OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository clientRegistrationRepository,
            OAuth2AuthorizedClientService authorizedClientService
    ) {
        AuthorizedClientServiceOAuth2AuthorizedClientManager manager =
                new AuthorizedClientServiceOAuth2AuthorizedClientManager(clientRegistrationRepository, authorizedClientService);

        manager.setAuthorizedClientProvider(OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials()
                .refreshToken()
                .build());
        return manager;
    }

    private static RestClient.ResponseSpec.ErrorHandler accountCodeHandler() {
        return (request, response) -> {
            HttpStatusCode statusCode = response.getStatusCode();
            if (statusCode.isSameCodeAs(HttpStatus.UNPROCESSABLE_CONTENT)) {
                throw new InsufficientFundsException();
            } else if (statusCode.isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new AccountNotFoundException("Account not found");
            }
        };
    }
}
