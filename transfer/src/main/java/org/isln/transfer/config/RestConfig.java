package org.isln.transfer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestConfig {
    @Value("${account.api.path}")
    private String accountApiBasePath;
    @Bean
    public RestClient accountRestClient() {
        return RestClient.builder().baseUrl(accountApiBasePath).build();
    }
}
