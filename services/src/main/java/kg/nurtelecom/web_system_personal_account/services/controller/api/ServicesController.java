package kg.nurtelecom.web_system_personal_account.services.controller.api;

import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceAvailableDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceCategoryDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.services.provider.ServicesProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/services")
public class ServicesController {

    private final ServicesProvider servicesProvider;

    @GetMapping("/enabled")
    public ResponseEntity<List<ServiceEnabledDto>> getEnabledServices() {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.getEnabledServices(userId, 20));
    }

    @GetMapping("/available")
    public ResponseEntity<List<ServiceAvailableDto>> getAvailableServices() {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.getAvailableServices(userId));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<ServiceCategoryDto>> getCategoryServices() {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.getCategoryServices(userId));
    }

    private UUID resolveUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}