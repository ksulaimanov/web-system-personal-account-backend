package kg.nurtelecom.web_system_personal_account.auth.notification;

import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NotificationRouter implements NotificationService {

    private final Map<NotificationChannel, OtpSender> senders;

    public NotificationRouter(List<OtpSender> otpSenders) {
        this.senders = otpSenders.stream()
                .collect(Collectors.toMap(
                        OtpSender::getChannel,
                        sender -> sender
                ));
    }

    @Override
    public void sendOtp(String phone, String channel, String code) {
        this.sendOtp(channel, phone, code, Map.of());
    }

    @Override
    public SendResult sendOtp(
            String channel,
            String destination,
            String otp,
            Map<String, Object> meta
    ) {
        NotificationChannel notificationChannel = this.resolveChannel(channel);
        OtpSender otpSender = this.senders.get(notificationChannel);

        if (otpSender == null) {
            throw this.buildUnsupportedChannelException(channel, meta);
        }

        return otpSender.sendOtp(destination, otp, meta);
    }

    private NotificationChannel resolveChannel(String channel) {
        String traceId = this.resolveTraceId(null);

        if (channel == null || channel.isBlank()) {
            throw new NotificationException(
                    NotificationErrorCode.UNSUPPORTED_CHANNEL,
                    "Notification channel is blank",
                    traceId
            );
        }

        try {
            return NotificationChannel.valueOf(channel.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new NotificationException(
                    NotificationErrorCode.UNSUPPORTED_CHANNEL,
                    "Unsupported notification channel: " + channel,
                    traceId,
                    exception
            );
        }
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