package kg.nurtelecom.web_system_personal_account.settings.storage.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailChangeOtpEntry implements Serializable {

    private UUID userId;
    private String newEmail;
    private String code;
    private int attempts;
    private long createdAt;
    private Instant blockedUntil;
}