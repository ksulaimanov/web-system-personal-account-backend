package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.BalanceDto;
import kg.nurtelecom.web_system_personal_account.profile.service.provider.BalanceProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile/balance")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceProvider balanceProvider;

    @GetMapping
    public ResponseEntity<BalanceDto> getBalance() {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(balanceProvider.getBalance(userId));
    }

    private UUID resolveUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
