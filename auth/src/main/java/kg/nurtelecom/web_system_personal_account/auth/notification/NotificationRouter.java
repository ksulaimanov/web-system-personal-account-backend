package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.common.exception.NotificationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationException;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class NotificationRouter {

    private final Map<NotificationChannel, OtpSender> senders;

    public NotificationRouter(List<OtpSender> otpSenders) {
        this.senders = otpSenders.stream()
                .collect(Collectors.toMap(
                        OtpSender::getChannel,
                        sender -> sender
                ));
    }

    public SendResult sendOtp(
            NotificationChannel channel,
            String destination,
            String otp,
            Map<String, Object> meta
    ) {
        if (channel == null) {
            throw this.buildUnsupportedChannelException("null", meta);
        }

        OtpSender otpSender = this.senders.get(channel);

        if (otpSender == null) {
            throw this.buildUnsupportedChannelException(channel.name(), meta);
        }

        return otpSender.sendOtp(destination, otp, meta);
    }

    private NotificationException buildUnsupportedChannelException(
            String channel,
            Map<String, Object> meta
    ) {
        String traceId = this.resolveTraceId(meta);

        return new NotificationException(
                NotificationErrorCode.UNSUPPORTED_CHANNEL,
                "Unsupported notification channel: " + channel,
                traceId
        );
    }

    private String resolveTraceId(Map<String, Object> meta) {
        String traceIdFromMdc = MDC.get("traceId");
        if (traceIdFromMdc != null && !traceIdFromMdc.isBlank()) {
            return traceIdFromMdc;
        }

        if (meta != null) {
            Object traceId = meta.get("traceId");
            if (traceId != null) {
                return traceId.toString();
            }
        }

        return "unknown";
    }
}