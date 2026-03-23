package kg.nurtelecom.web_system_personal_account.billing.client;

import kg.nurtelecom.web_system_personal_account.billing.integration.BillingErrorHandler;
import kg.nurtelecom.web_system_personal_account.billing.payload.request.TransactionFilterRequest;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BillingHttpClient {

    private static final DateTimeFormatter BILLING_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RestClient billingRestClient;
    private final BillingErrorHandler errorHandler;

    public BillingBalanceResponse getBalance(String ban) {
        try {
            return billingRestClient.get()
                    .uri("/api/balances/{ban}", ban)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw errorHandler.mapFailure("getBalance",
                                new RuntimeException("HTTP " + res.getStatusCode()));
                    })
                    .body(BillingBalanceResponse.class);
        } catch (Exception e) {
            throw errorHandler.mapFailure("getBalance", e);
        }
    }

    public BillingProfileResponse getProfile(String ban) {
        try {
            return billingRestClient.get()
                    .uri("/api/profiles/{ban}", ban)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw errorHandler.mapFailure("getProfile",
                                new RuntimeException("HTTP " + res.getStatusCode()));
                    })
                    .body(BillingProfileResponse.class);
        } catch (Exception e) {
            throw errorHandler.mapFailure("getProfile", e);
        }
    }

    public List<BillingServiceResponse> getEnabledServices(String ban) {
        try {
            return billingRestClient.get()
                    .uri("/api/services/{ban}/enabled", ban)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw errorHandler.mapFailure("getEnabledServices",
                                new RuntimeException("HTTP " + res.getStatusCode()));
                    })
                    .body(new ParameterizedTypeReference<List<BillingServiceResponse>>() {});
        } catch (Exception e) {
            throw errorHandler.mapFailure("getEnabledServices", e);
        }
    }

    public List<BillingTariffPlanResponse> getAvailableTariffPlans(String ban) {
        try {
            return billingRestClient.get()
                    .uri("/api/price-plans/{ban}/available", ban)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw errorHandler.mapFailure("getAvailablePricePlans",
                                new RuntimeException("HTTP " + res.getStatusCode()));
                    })
                    .body(new ParameterizedTypeReference<List<BillingTariffPlanResponse>>() {});
        } catch (Exception e) {
            throw errorHandler.mapFailure("getAvailablePricePlans", e);
        }
    }

    public BillingPageResponse<BillingTransactionResponse> getTransactions(
            String ban, LocalDateTime from, LocalDateTime to, int page, int size) {
        try {
            TransactionFilterRequest body = new TransactionFilterRequest(
                    from.format(BILLING_DATE_FORMAT),
                    to.format(BILLING_DATE_FORMAT)
            );
            return billingRestClient.post()
                    .uri(u -> u.path("/api/transactions/{ban}")
                            .queryParam("page", page)
                            .queryParam("size", size)
                            .queryParam("sort", "id,desc")
                            .build(ban))
                    .body(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw errorHandler.mapFailure("getTransactions",
                                new RuntimeException("HTTP " + res.getStatusCode()));
                    })
                    .body(new ParameterizedTypeReference<BillingPageResponse<BillingTransactionResponse>>() {});
        } catch (Exception e) {
            throw errorHandler.mapFailure("getTransactions", e);
        }
    }

    public void changePricePlan(String ban, String pricePlanId) {
        try {
            billingRestClient.post()
                    .uri("/api/subscriptions/price-plans/{ban}/{pricePlanId}/change",
                            ban, pricePlanId)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw errorHandler.mapFailure("changePricePlan",
                                new RuntimeException("HTTP " + res.getStatusCode()));
                    })
                    .toBodilessEntity();
        } catch (Exception e) {
            throw errorHandler.mapFailure("changePricePlan", e);
        }
    }
}
