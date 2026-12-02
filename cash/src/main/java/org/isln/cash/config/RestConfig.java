package org.isln.cash.config;

import org.isln.account.client.AccountsApi;
import org.isln.cash.exception.AccountNotFoundException;
import org.isln.cash.exception.InsufficientFundsException;
import org.isln.notification.client.NotificationApi;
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
import org.springframework.web.client.RestClient;

@Configuration
@RefreshScope
public class RestConfig {
    @Value("${account.api.path}")
    private String accountApiBasePath;
    @Value("${notification.api.path}")
    private String notificationApiBasePath;

    @Bean
    @LoadBalanced
    @Scope("prototype")
    @Primary
    @Profile("prod")
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public AccountsApi accountsApi(RestClient.Builder builder) {
        return new AccountsApi(new org.isln.account.ApiClient(
                builder.baseUrl(accountApiBasePath)
                        .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                        .build())
        );
    }

    @Bean
    public NotificationApi notificationApi(RestClient.Builder builder) {
        return new NotificationApi(
                new org.isln.notification.ApiClient(builder.baseUrl(notificationApiBasePath).build())
        );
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
