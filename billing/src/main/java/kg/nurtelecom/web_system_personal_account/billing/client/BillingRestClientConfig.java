package kg.nurtelecom.web_system_personal_account.billing.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class BillingRestClientConfig {

    @Value("${billing.client.base-url}")
    private String baseUrl;

    @Value("${billing.client.api-key}")
    private String apiKey;

    @Value("${billing.client.connect-timeout}")
    private Duration connectTimeout;

    @Value("${billing.client.read-timeout}")
    private Duration readTimeout;

    @Bean
    public RestClient billingRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) connectTimeout.toMillis());
        factory.setReadTimeout((int) readTimeout.toMillis());

        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Service-Api-Key", apiKey)
                .requestFactory(factory)
                .build();
    }
}
