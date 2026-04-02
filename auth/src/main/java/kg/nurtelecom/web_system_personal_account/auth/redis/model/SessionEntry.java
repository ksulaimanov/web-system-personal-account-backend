package kg.nurtelecom.web_system_personal_account.auth.redis.model;

import java.io.Serializable;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SessionEntry implements Serializable {

    private UUID userId;
    private String phone;
    private long createdAt;
}