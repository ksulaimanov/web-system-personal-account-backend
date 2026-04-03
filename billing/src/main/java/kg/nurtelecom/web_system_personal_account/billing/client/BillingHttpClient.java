package kg.nurtelecom.web_system_personal_account.billing.client;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import kg.nurtelecom.web_system_personal_account.billing.integration.BillingErrorHandler;
import kg.nurtelecom.web_system_personal_account.billing.payload.request.TransactionFilterRequest;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingBalanceResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingPageResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingProfileResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceAvailableResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceCategoryResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceEnabledResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceOperationResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingTariffPlanResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingTransactionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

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
                    .body(BillingBalanceResponse.class);
        } catch (Exception ex) {
            throw errorHandler.mapFailure("getBalance", ex);
        }
    }

    public BillingProfileResponse getProfile(String ban, String language) {
        try {
            return billingRestClient.get()
                    .uri("/api/profiles/{ban}", ban)
                    .header("Accept-Language", language)
                    .retrieve()
                    .body(BillingProfileResponse.class);
        } catch (Exception ex) {
            throw errorHandler.mapFailure("getProfile", ex);
        }
    }

    public List<BillingServiceCategoryResponse> getCategoryServices() {
        try {
            return billingRestClient.get()
                    .uri("/api/services/categories")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<BillingServiceCategoryResponse>>() {});
        } catch (Exception ex) {
            throw errorHandler.mapFailure("getServicesCategories", ex);
        }
    }

    public List<BillingServiceAvailableResponse> getAvailableServices(String ban) {
        try {
            return billingRestClient.get()
                    .uri("/api/services/{ban}/available", ban)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<BillingServiceAvailableResponse>>() {});
        } catch (Exception ex) {
            throw errorHandler.mapFailure("getAvailableServices", ex);
        }
    }

    public List<BillingServiceEnabledResponse> getEnabledServices(String ban) {
        try {
            return billingRestClient.get()
                    .uri("/api/services/{ban}/enabled", ban)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<BillingServiceEnabledResponse>>() {});
        } catch (Exception ex) {
            throw errorHandler.mapFailure("getEnabledServices", ex);
        }
    }

    public BillingServiceOperationResponse enableService(String ban, Long serviceId) {
        try {
            return billingRestClient.post()
                    .uri("/api/subscriptions/services/{ban}/{serviceId}/enable", ban, serviceId)
                    .retrieve()
                    .body(BillingServiceOperationResponse.class);
        } catch (Exception ex) {
            throw errorHandler.mapFailure("enableService", ex);
        }
    }

    public BillingServiceOperationResponse disableService(String ban, Long serviceId) {
        try {
            return billingRestClient.post()
                    .uri("/api/subscriptions/services/{ban}/{serviceId}/disable", ban, serviceId)
                    .retrieve()
                    .body(BillingServiceOperationResponse.class);
        } catch (Exception ex) {
            throw errorHandler.mapFailure("disableService", ex);
        }
    }

    public List<BillingTariffPlanResponse> getAvailableTariffPlans(String ban, String language) {
        try {
            return billingRestClient.get()
                    .uri("/api/price-plans/{ban}/available", ban)
                    .header("Accept-Language", language)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<BillingTariffPlanResponse>>() {});
        } catch (Exception ex) {
            throw errorHandler.mapFailure("getAvailablePricePlans", ex);
        }
    }

    public BillingPageResponse<BillingTransactionResponse> getTransactions(
            String ban, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        try {
            TransactionFilterRequest body = new TransactionFilterRequest(
                    from.format(BILLING_DATE_FORMAT),
                    to.format(BILLING_DATE_FORMAT)
            );

            return billingRestClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/transactions/{ban}")
                            .queryParam("page", pageable.getPageNumber())
                            .queryParam("size", pageable.getPageSize())
                            .build(ban))
                    .body(body)
                    .retrieve()
                    .body(new ParameterizedTypeReference<BillingPageResponse<BillingTransactionResponse>>() {});
        } catch (Exception ex) {
            throw errorHandler.mapFailure("getTransactions", ex);
        }
    }

    public void changePricePlan(String ban, String pricePlanId) {
        try {
            billingRestClient.post()
                    .uri("/api/subscriptions/price-plans/{ban}/{pricePlanId}/change", ban, pricePlanId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            throw errorHandler.mapFailure("changePricePlan", ex);
        }
    }
}