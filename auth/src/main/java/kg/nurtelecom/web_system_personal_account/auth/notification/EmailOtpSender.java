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

@Component
public class EmailOtpSender implements OtpSender {

    private static final Logger log = LoggerFactory.getLogger(EmailOtpSender.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final String subject;

    public EmailOtpSender(
            JavaMailSender mailSender,
            @Value("${SMTP_FROM:${SMTP_USERNAME}}") String from,
            @Value("${SMTP_OTP_SUBJECT:Your OTP code}") String subject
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
                    "traceId={} action=email_otp_send result=FAILED_PERMANENT channel={} destination={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail
            );
            return SendResult.FAILED_PERMANENT;
        }

        try {
            SimpleMailMessage message = this.buildMessage(destination, otp);
            this.mailSender.send(message);

            log.info(
                    "traceId={} action=email_otp_send result=SENT channel={} destination={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail
            );
            return SendResult.SENT;
        } catch (MailParseException | MailPreparationException exception) {
            log.warn(
                    "traceId={} action=email_otp_send result=FAILED_PERMANENT channel={} destination={} errorClass={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    exception.getClass().getSimpleName()
            );
            return SendResult.FAILED_PERMANENT;
        } catch (MailAuthenticationException exception) {
            log.warn(
                    "traceId={} action=email_otp_send result=FAILED_TEMPORARY channel={} destination={} errorClass={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    exception.getClass().getSimpleName()
            );
            return SendResult.FAILED_TEMPORARY;
        } catch (MailSendException exception) {
            return this.handleMailSendException(exception, traceId, maskedEmail);
        } catch (MailException exception) {
            log.warn(
                    "traceId={} action=email_otp_send result=FAILED_TEMPORARY channel={} destination={} errorClass={}",
                    traceId,
                    this.getChannel(),
                    maskedEmail,
                    exception.getClass().getSimpleName()
            );
            return SendResult.FAILED_TEMPORARY;
        }
    }

    private SimpleMailMessage buildMessage(String destination, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(this.from);
        message.setTo(destination);
        message.setSubject(this.subject);
        message.setText(this.buildBody(otp));
        return message;
    }

    private String buildBody(String otp) {
        return """
                Your one-time password is: %s

                If you did not request this code, ignore this email.
                """.formatted(otp);
    }

    private SendResult handleMailSendException(
            MailSendException exception,
            String traceId,
            String maskedEmail
    ) {
        SendResult result = this.looksPermanent(exception)
                ? SendResult.FAILED_PERMANENT
                : SendResult.FAILED_TEMPORARY;

        log.warn(
                "traceId={} action=email_otp_send result={} channel={} destination={} errorClass={}",
                traceId,
                result,
                this.getChannel(),
                maskedEmail,
                exception.getClass().getSimpleName()
        );

        return result;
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

    private boolean looksPermanent(MailSendException exception) {
        String message = exception.getMessage();
        if (message == null) {
            return false;
        }

        String normalizedMessage = message.toLowerCase();
        return normalizedMessage.contains("invalid")
                || normalizedMessage.contains("recipient address rejected")
                || normalizedMessage.contains("550")
                || normalizedMessage.contains("551")
                || normalizedMessage.contains("553");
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