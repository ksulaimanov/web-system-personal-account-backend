package kg.nurtelecom.web_system_personal_account.services.controller.api;

import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceAvailableDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceCategoryDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceOperationDto;
import kg.nurtelecom.web_system_personal_account.services.provider.ServicesProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/services")
public class ServicesController {

    private final ServicesProvider servicesProvider;

    @GetMapping
    public ResponseEntity<List<ServiceEnabledDto>> getActiveServices() {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.getActiveServices(userId, 20));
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

    @PostMapping("/{serviceId}/enable")
    public ResponseEntity<ServiceOperationDto> enableService(@PathVariable Long serviceId) {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.enableService(userId, serviceId));
    }

    @PostMapping("/{serviceId}/disable")
    public ResponseEntity<ServiceOperationDto> disableService(@PathVariable Long serviceId) {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.disableService(userId, serviceId));
    }

    private UUID resolveUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}