package kg.nurtelecom.web_system_personal_account.auth.service;

import jakarta.servlet.http.HttpServletRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.ClientInfo;
import org.springframework.stereotype.Service;

@Service
public class ClientInfoExtractorService {

    public ClientInfo extract(String forwardedFor, String realIp, String userAgent, HttpServletRequest request) {
        return new ClientInfo(
                extractIp(forwardedFor, realIp, request),
                extractUserAgent(userAgent)
        );
    }

    private String extractIp(String forwardedFor, String realIp, HttpServletRequest request) {
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }

    private String extractUserAgent(String userAgent) {
        return (userAgent == null || userAgent.isBlank())
                ? "unknown"
                : userAgent;
    }
}
