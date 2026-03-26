package kg.nurtelecom.web_system_personal_account.billing.client;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(BillingClientProperties.class)
public class BillingRestClientConfig {

    @Bean
    public RestClient billingRestClient(BillingClientProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) properties.getConnectTimeout().toMillis());
        factory.setReadTimeout((int) properties.getReadTimeout().toMillis());

        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Service-Api-Key", properties.getApiKey())
                .defaultHeader("Accept-Language", "RU")
                .requestFactory(factory)
                .build();
    }
}