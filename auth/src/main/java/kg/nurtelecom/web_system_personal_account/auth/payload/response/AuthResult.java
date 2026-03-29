package kg.nurtelecom.web_system_personal_account.auth.payload.response;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResult {

    private AuthStatus status;
    private AuthChannel channel;
    private String sessionId;
    private UUID userId;
}
