package kg.nurtelecom.web_system_personal_account.auth.service;

import org.springframework.stereotype.Service;

@Service
public class NormalizePhoneService {

    private static boolean isNurTelecomCode(int code) {
        return (code >= 500 && code <= 509) ||
                (code >= 700 && code <= 709);
    }

    public String normalizePhone(String raw) {

        if (raw == null || raw.isBlank()) {
            return null;
        }

        String digits = raw.replaceAll("\\D", "");

        if (digits.startsWith("0") && digits.length() == 10) {
            digits = "996" + digits.substring(1);
        }

        if (digits.length() == 9) {
            digits = "996" + digits;
        }

        if (digits.length() != 12 || !digits.startsWith("996")) {
            return null;
        }

        int operatorCode = Integer.parseInt(digits.substring(3, 6));

        if (!isNurTelecomCode(operatorCode)) {
            return null;
        }

        return digits;
    }
}
