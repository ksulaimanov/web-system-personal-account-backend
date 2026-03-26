package kg.nurtelecom.web_system_personal_account.services.payload.response;

import jakarta.validation.constraints.NotBlank;

public record ServiceCategoryDto(
        String id,
        String title,
        Long displayOrder
){
}