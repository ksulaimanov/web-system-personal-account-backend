package kg.nurtelecom.web_system_personal_account.auth.storage.model;

import java.io.Serializable;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OtpEntry implements Serializable {

    private String code;
    private int attempts;
    private long createdAt;
    private Instant blockedUntil;
}
