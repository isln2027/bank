package org.isln.bank.ui.config;


import org.isln.account.client.AccountsApi;
import org.isln.bank.ui.exception.AccountNotFoundException;
import org.isln.bank.ui.exception.InsufficientFundsException;
import org.isln.cash.client.CashApi;
import org.isln.transfer.client.TransferApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

@Configuration
public class RestConfiguration {
    @Value("${gateway.api.path}")
    private String gatewayPath;

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .baseUrl(gatewayPath)
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                .build();
    }


    @Bean
    public AccountsApi accountsApi() {
        return new AccountsApi(new org.isln.account.ApiClient(
                RestClient.builder()
                        .baseUrl(gatewayPath + "/account")
                        .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                        .build())
        );
    }

    @Bean
    public TransferApi transferApi() {
        return new TransferApi(
                new org.isln.transfer.ApiClient(
                RestClient.builder()
                        .baseUrl(gatewayPath + "/transfer")
                        .defaultStatusHandler(HttpStatusCode::is4xxClientError, accountCodeHandler())
                        .build())
        );
    }

    @Bean
    public CashApi cashApi() {
        return new CashApi(new org.isln.cash.ApiClient(
                RestClient.builder()
                        .baseUrl(gatewayPath + "/cash")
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
