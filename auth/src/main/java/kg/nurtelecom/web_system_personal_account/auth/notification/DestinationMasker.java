package kg.nurtelecom.web_system_personal_account.auth.notification;

public final class DestinationMasker {

    private DestinationMasker() {
    }

    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "***";
        }

        int atIndex = email.indexOf('@');
        if (atIndex <= 1 || atIndex == email.length() - 1) {
            return "***";
        }

        String localPart = email.substring(0, atIndex);
        String domainPart = email.substring(atIndex);

        if (localPart.length() == 1) {
            return "*".concat(domainPart);
        }

        if (localPart.length() == 2) {
            return localPart.charAt(0) + "*" + domainPart;
        }

        return localPart.charAt(0)
                + "***"
                + localPart.charAt(localPart.length() - 1)
                + domainPart;
    }
}