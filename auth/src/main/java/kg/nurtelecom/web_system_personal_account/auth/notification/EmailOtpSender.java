package kg.nurtelecom.web_system_personal_account.auth.notification;

import jakarta.mail.internet.InternetAddress;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationException;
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

    public EmailOtpSender(
            JavaMailSender mailSender,
            @Value("${notification.email.from:${SMTP_FROM:${SMTP_USERNAME:no-reply@example.com}}}")
            String from,
            @Value("${notification.email.subject:${SMTP_OTP_SUBJECT:Your OTP code}}")
            String subject
    ) {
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
        String traceId = this.resolveTraceId(meta);
        String maskedEmail = DestinationMasker.maskEmail(destination);

        if (!this.isValidEmail(destination)) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorCode={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    NotificationErrorCode.INVALID_DESTINATION.name().toLowerCase()
            );

            throw new NotificationException(
                    NotificationErrorCode.INVALID_DESTINATION,
                    "Invalid email destination",
                    traceId
            );
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(this.from);
            message.setTo(destination);
            message.setSubject(this.subject);
            message.setText(this.buildBody(otp));

            this.mailSender.send(message);

            log.info(
                    "traceId={} channel={} destination={} status={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    SendResult.SENT
            );

            return SendResult.SENT;
        } catch (MailParseException | MailPreparationException exception) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorCode={} errorClass={} errorMessage={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    NotificationErrorCode.DELIVERY_FAILED.name().toLowerCase(),
                    exception.getClass().getSimpleName(),
                    this.safeMessage(exception)
            );

            throw new NotificationException(
                    NotificationErrorCode.DELIVERY_FAILED,
                    "Email delivery failed",
                    traceId,
                    exception
            );
        } catch (MailAuthenticationException exception) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorCode={} errorClass={} errorMessage={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE.name().toLowerCase(),
                    exception.getClass().getSimpleName(),
                    this.safeMessage(exception)
            );

            throw new NotificationException(
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE,
                    "Notification service temporarily unavailable",
                    traceId,
                    exception
            );
        } catch (MailSendException exception) {
            if (this.looksPermanent(exception)) {
                log.warn(
                        "traceId={} channel={} destination={} status=failed errorCode={} errorClass={} errorMessage={}",
                        traceId,
                        this.getChannel(),
                        maskedEmail,
                        NotificationErrorCode.DELIVERY_FAILED.name().toLowerCase(),
                        exception.getClass().getSimpleName(),
                        this.safeMessage(exception)
                );

                throw new NotificationException(
                        NotificationErrorCode.DELIVERY_FAILED,
                        "Email delivery failed",
                        traceId,
                        exception
                );
            }

            log.warn(
                    "traceId={} channel={} destination={} status=failed errorCode={} errorClass={} errorMessage={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE.name().toLowerCase(),
                    exception.getClass().getSimpleName(),
                    this.safeMessage(exception)
            );

            throw new NotificationException(
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE,
                    "Notification service temporarily unavailable",
                    traceId,
                    exception
            );
        } catch (MailException exception) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorCode={} errorClass={} errorMessage={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE.name().toLowerCase(),
                    exception.getClass().getSimpleName(),
                    this.safeMessage(exception)
            );

            throw new NotificationException(
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE,
                    "Notification service temporarily unavailable",
                    traceId,
                    exception
            );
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

        if (meta != null) {
            Object traceId = meta.get("traceId");
            if (traceId != null) {
                return traceId.toString();
            }
        }

        return UUID.randomUUID().toString();
    }

    private boolean looksPermanent(MailSendException exception) {
        String message = this.safeMessage(exception).toLowerCase();

        return message.contains("invalid")
                || message.contains("recipient address rejected")
                || message.contains("550")
                || message.contains("551")
                || message.contains("553");
    }

    private String safeMessage(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return "unknown_error";
        }
        return message;
    }
}