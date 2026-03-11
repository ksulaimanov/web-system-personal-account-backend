package kg.nurtelecom.web_system_personal_account.auth.notification;

import jakarta.mail.internet.InternetAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class EmailOtpSender implements OtpSender {

    private static final Logger log = LoggerFactory.getLogger(EmailOtpSender.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final String subject;

    public EmailOtpSender(JavaMailSender mailSender,
                          @Value("${notification.email.from}") String from,
                          @Value("${notification.email.subject}") String subject) {
        this.mailSender = mailSender;
        this.from = from;
        this.subject = subject;
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public SendResult sendOtp(String destination, String otp, Map<String, Object> meta) {
        String traceId = resolveTraceId(meta);
        String maskedEmail = DestinationMasker.maskEmail(destination);

        if (!isValidEmail(destination)) {
            log.warn(
                    "email_otp_send result=FAILED_PERMANENT error_code=delivery_failed destination={} traceId={} message=invalid_email",
                    maskedEmail,
                    traceId
            );
            return SendResult.FAILED_PERMANENT;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(destination);
            message.setSubject(subject);
            message.setText(buildBody(otp));

            mailSender.send(message);

            log.info(
                    "email_otp_send result=SENT channel={} destination={} traceId={}",
                    getChannel(),
                    maskedEmail,
                    traceId
            );
            return SendResult.SENT;
        } catch (MailParseException | MailPreparationException exception) {
            log.warn(
                    "email_otp_send result=FAILED_PERMANENT error_code=delivery_failed destination={} traceId={} error_class={} error_message={}",
                    maskedEmail,
                    traceId,
                    exception.getClass().getSimpleName(),
                    safeMessage(exception)
            );
            return SendResult.FAILED_PERMANENT;
        } catch (MailAuthenticationException exception) {
            log.warn(
                    "email_otp_send result=FAILED_TEMPORARY error_code=temporarily_unavailable destination={} traceId={} error_class={} error_message={}",
                    maskedEmail,
                    traceId,
                    exception.getClass().getSimpleName(),
                    safeMessage(exception)
            );
            return SendResult.FAILED_TEMPORARY;
        } catch (MailSendException exception) {
            if (looksPermanent(exception)) {
                log.warn(
                        "email_otp_send result=FAILED_PERMANENT error_code=delivery_failed destination={} traceId={} error_class={} error_message={}",
                        maskedEmail,
                        traceId,
                        exception.getClass().getSimpleName(),
                        safeMessage(exception)
                );
                return SendResult.FAILED_PERMANENT;
            }

            log.warn(
                    "email_otp_send result=FAILED_TEMPORARY error_code=temporarily_unavailable destination={} traceId={} error_class={} error_message={}",
                    maskedEmail,
                    traceId,
                    exception.getClass().getSimpleName(),
                    safeMessage(exception)
            );
            return SendResult.FAILED_TEMPORARY;
        } catch (MailException exception) {
            log.warn(
                    "email_otp_send result=FAILED_TEMPORARY error_code=temporarily_unavailable destination={} traceId={} error_class={} error_message={}",
                    maskedEmail,
                    traceId,
                    exception.getClass().getSimpleName(),
                    safeMessage(exception)
            );
            return SendResult.FAILED_TEMPORARY;
        }
    }

    private String buildBody(String otp) {
        return """
                Your one-time password is: %s

                If you did not request this code, ignore this email.
                """.formatted(otp);
    }

    private boolean isValidEmail(String email) {
        try {
            InternetAddress address = new InternetAddress(email);
            address.validate();
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    private String resolveTraceId(Map<String, Object> meta) {
        String traceIdFromMdc = MDC.get("traceId");
        if (traceIdFromMdc != null && !traceIdFromMdc.isBlank()) {
            return traceIdFromMdc;
        }

        String traceFromMdc = MDC.get("trace");
        if (traceFromMdc != null && !traceFromMdc.isBlank()) {
            return traceFromMdc;
        }

        if (meta != null) {
            Object traceId = meta.get("traceId");
            if (traceId != null) {
                return traceId.toString();
            }
        }

        return UUID.randomUUID().toString();
    }

    private boolean looksPermanent(MailSendException exception) {
        String message = safeMessage(exception).toLowerCase();
        return message.contains("invalid")
                || message.contains("recipient address rejected")
                || message.contains("550")
                || message.contains("551")
                || message.contains("553");
    }

    private String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null ? "unknown_error" : message;
    }
}