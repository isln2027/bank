package org.isln.bank.ui.config;


import org.isln.account.client.AccountsApi;
import org.isln.bank.ui.exception.AccountNotFoundException;
import org.isln.bank.ui.exception.InsufficientFundsException;
import org.isln.cash.client.CashApi;
import org.isln.transfer.client.TransferApi;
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
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;

@Configuration
@RefreshScope
public class RestConfiguration {
    @Value("${gateway.api.path}")
    private String gatewayPath;

    @Bean
    @LoadBalanced
    @Scope("prototype")
    @Primary
    @Profile("prod")
    public RestClient.Builder loadBalancedRestClientBuilder(OAuth2ClientHttpRequestInterceptor oauth2interceptor) {
        System.out.println(gatewayPath);
        return RestClient.builder()
                .requestInterceptor(oauth2interceptor)
                .requestInterceptor((request, body, execution) -> {
                    System.out.println(request.getHeaders().getFirst("Authorization"));
                    return execution.execute(request, body);
                });
    }

    @Bean
    public AccountsApi accountsApi(RestClient.Builder builder) {
        return new AccountsApi(new org.isln.account.ApiClient(
                builder.baseUrl(gatewayPath + "/account")
                        .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                        .build())
        );
    }

    @Bean
    public TransferApi transferApi(RestClient.Builder builder) {
        return new TransferApi(
                new org.isln.transfer.ApiClient(
                        builder.baseUrl(gatewayPath + "/transfer")
                                .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                                .build())
        );
    }

    @Bean
    public CashApi cashApi(RestClient.Builder builder) {
        return new CashApi(new org.isln.cash.ApiClient(
                builder.baseUrl(gatewayPath + "/cash")
                        .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                        .build())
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
