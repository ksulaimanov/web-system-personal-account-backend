package kg.nurtelecom.web_system_personal_account.services.controller.api;

import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceOperationDto;
import kg.nurtelecom.web_system_personal_account.services.provider.ServicesProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/subscriptions/services")
@RequiredArgsConstructor
public class ServiceSubscriptionController {

    private final ServicesProvider servicesProvider;

    @PostMapping("/{serviceId}/enable")
    public ResponseEntity<ServiceOperationDto> enableServices(
            @PathVariable("serviceId") Long serviceId
    ) {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.enableService(userId, serviceId));
    }

    @PostMapping("/{serviceId}/disable")
    public ResponseEntity<ServiceOperationDto> disableServices(
            @PathVariable("serviceId") Long serviceId
    ) {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.disableService(userId, serviceId));
    }

    private UUID resolveUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
