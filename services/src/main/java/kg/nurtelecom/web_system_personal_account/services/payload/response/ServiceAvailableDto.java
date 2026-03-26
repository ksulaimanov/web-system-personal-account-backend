package kg.nurtelecom.web_system_personal_account.services.payload.response;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ServiceAvailableDto(
    String id,
    String title,
    String subTitle,
    BigDecimal cost,
    Long categoryId
){
}
