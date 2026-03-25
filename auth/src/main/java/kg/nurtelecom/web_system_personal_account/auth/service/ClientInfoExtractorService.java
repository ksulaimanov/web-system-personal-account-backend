package kg.nurtelecom.web_system_personal_account.auth.service;

import jakarta.servlet.http.HttpServletRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.ClientInfo;
import org.springframework.stereotype.Service;

@Service
public class ClientInfoExtractorService {

    public ClientInfo extract(HttpServletRequest request) {
        String ip = extractIp(request);
        String userAgent = extractUserAgent(request);
        return new ClientInfo(ip, userAgent);
    }

    private String extractIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            String[] ips = xff.split(",");
            return ips[0].trim();
        }

        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }

    private String extractUserAgent(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        return (userAgent == null || userAgent.isBlank()) ? "unknown" : userAgent;
    }
}
