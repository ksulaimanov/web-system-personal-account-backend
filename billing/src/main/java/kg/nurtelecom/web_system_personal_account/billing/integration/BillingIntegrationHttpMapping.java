package kg.nurtelecom.web_system_personal_account.billing.integration;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationException;
import lombok.experimental.UtilityClass;
import org.springframework.http.HttpStatus;

@UtilityClass
public class BillingIntegrationHttpMapping {

    public HttpStatus resolvePersonalAccountHttpStatus(BillingIntegrationException exception) {
        int statusCode = exception.getPersonalAccountHttpStatus();
        if (statusCode == HttpStatus.BAD_GATEWAY.value()) {
            return HttpStatus.BAD_GATEWAY;
        }
        if (statusCode == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        return HttpStatus.SERVICE_UNAVAILABLE;
    }

    public ErrorCode resolveErrorCode(HttpStatus responseStatus) {
        if (responseStatus == HttpStatus.BAD_GATEWAY) {
            return ErrorCode.BAD_GATEWAY;
        }
        return ErrorCode.SERVICE_UNAVAILABLE;
    }

    public String resolveClientMessage(HttpStatus responseStatus) {
        if (responseStatus == HttpStatus.BAD_GATEWAY) {
            return "Ошибка внешнего сервиса";
        }
        return "Сервис временно недоступен";
    }
}