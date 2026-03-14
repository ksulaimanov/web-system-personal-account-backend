package kg.nurtelecom.web_system_personal_account.auth.redis.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SessionEntry implements Serializable {

    private UUID userId;
    private String phone;
    private long createdAt;
}