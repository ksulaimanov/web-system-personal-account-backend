package kg.nurtelecom.web_system_personal_account.auth.notification.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationService;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class EmailNotificationService implements NotificationService {

    private final JavaMailSender mailSender;
    private final String subject;
    private final String from;

    public EmailNotificationService(
            JavaMailSender mailSender,
            @Value("${spring.mail.subject}") String subject,
            @Value("${spring.mail.username}") String from
    ) {
        this.mailSender = mailSender;
        this.subject = subject;
        this.from = from;
    }

    @Override
    public AuthChannel getChannel() {
        return AuthChannel.EMAIL;
    }

    @Override
    public void sendOtp(String email, String code) {
        String traceId = resolveTraceId();
        String maskedEmail = EmailMask.maskEmail(email);

        if (!isValidEmail(email)) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorCode={}",
                    traceId,
                    AuthChannel.EMAIL,
                    maskedEmail,
                    NotificationErrorCode.INVALID_DESTINATION
            );

            throw new NotificationException(
                    NotificationErrorCode.INVALID_DESTINATION,
                    "Invalid email destination",
                    traceId
            );
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);

            helper.setFrom(from);
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(buildBody(code), true);

            mailSender.send(message);

            log.info(
                    "traceId={} channel={} destination={} status=sent",
                    traceId,
                    AuthChannel.EMAIL,
                    maskedEmail
            );

        } catch (MailException | MessagingException exception) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorClass={} errorMessage={}",
                    traceId,
                    AuthChannel.EMAIL,
                    maskedEmail,
                    exception.getClass().getSimpleName(),
                    safeMessage(exception)
            );

            throw new NotificationException(
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE,
                    "Email delivery failed",
                    traceId,
                    exception
            );
        }
    }

    private String buildBody(String code) {
        return """
                <p>Your verification code:</p>
                <h2>%s</h2>
                <p>If you didn't request this code, ignore this email.</p>
                """.formatted(code);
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

    private String resolveTraceId() {
        String traceId = MDC.get("traceId");
        return traceId != null ? traceId : UUID.randomUUID().toString();
    }

    private String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null ? "unknown_error" : message;
    }
}