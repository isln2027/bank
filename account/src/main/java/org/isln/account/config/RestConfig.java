package org.isln.account.config;

import org.isln.notification.client.NotificationApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;

@Configuration
@RefreshScope
public class RestConfig {
    @Value("${notification.api.path}")
    private String notificationApiPath;

    @Bean
    @LoadBalanced
    @Scope("prototype")
    @Primary
    @Profile("prod")
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public NotificationApi notificationApi(RestClient.Builder builder) {
        return new NotificationApi(
                new org.isln.notification.ApiClient(builder.baseUrl(notificationApiPath).build())
        );
    }
}
