package kg.nurtelecom.web_system_personal_account.auth.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public PasswordService() {
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder(12);
    }

    public String generatePasswordHash(String password){
        return bCryptPasswordEncoder.encode(password);
    }

    public boolean verifyPasswordHash(String password, String hashedPassword){
        return bCryptPasswordEncoder.matches(password, hashedPassword);
    }
}
