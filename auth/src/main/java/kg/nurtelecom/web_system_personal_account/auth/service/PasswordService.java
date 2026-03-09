package kg.nurtelecom.web_system_personal_account.auth.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthUserPasswordService {

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public AuthUserPasswordService() {
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder(12);
    }
}
