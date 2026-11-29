package org.isln.transfer.config;


import org.isln.account.ApiClient;
import org.isln.account.client.AccountsApi;
import org.isln.transfer.exception.AccountNotFoundException;
import org.isln.transfer.exception.InsufficientFundsException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

@Configuration
public class RestConfig {
    @Value("${account.api.path}")
    private String accountApiBasePath;

    @Bean
    public RestClient accountRestClient() {
        return RestClient.builder()
                .baseUrl(accountApiBasePath)
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                .build();
    }

    @Bean
    public ApiClient apiClient(RestClient restClient) {
        return new ApiClient(restClient);
    }

    @Bean
    public AccountsApi accountsApi(ApiClient apiClient) {
        return new AccountsApi(apiClient);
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
