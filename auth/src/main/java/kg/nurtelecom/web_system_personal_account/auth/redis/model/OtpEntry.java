package kg.nurtelecom.web_system_personal_account.auth.redis.model;

import lombok.*;

import java.io.Serializable;
import java.time.Instant;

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
