package kg.nurtelecom.web_system_personal_account.auth.notification.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationService;
import kg.nurtelecom.web_system_personal_account.common.error.ErrorResponse;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class EmailNotificationService implements NotificationService {

    private final JavaMailSender mailSender;
    private final OtpEmailTemplateRenderer templateRenderer;
    private final String subject;
    private final String from;

    public EmailNotificationService(
            JavaMailSender mailSender,
            OtpEmailTemplateRenderer templateRenderer,
            @Value("${spring.mail.subject}") String subject,
            @Value("${spring.mail.username}") String from
    ) {
        this.mailSender = mailSender;
        this.templateRenderer = templateRenderer;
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
        String maskedEmail = EmailMasker.maskEmail(email);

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

            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            String userName = extractNameFromEmail(email);
            String htmlBody = templateRenderer.renderHtml(userName, code);
            String textBody = templateRenderer.renderText(userName, code);

            helper.setFrom(new InternetAddress(from, "WSPA"));
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(textBody, htmlBody);

            mailSender.send(message);

            log.info(
                    "traceId={} channel={} destination={} status=sent",
                    traceId,
                    AuthChannel.EMAIL,
                    maskedEmail
            );
        } catch (MailException | MessagingException | java.io.UnsupportedEncodingException exception) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorClass={}",
                    traceId,
                    AuthChannel.EMAIL,
                    maskedEmail,
                    exception.getClass().getSimpleName(),
                    exception
            );

            throw new NotificationException(
                    NotificationErrorCode.TEMPORARILY_UNAVAILABLE,
                    "Email delivery failed",
                    traceId,
                    exception
            );
        }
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

    private String extractNameFromEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "пользователь";
        }
        String localPart = email.substring(0, email.indexOf('@'));
        return localPart.isBlank() ? "пользователь" : localPart;
    }

    private String resolveTraceId() {
        return ErrorResponse.currentTraceId();
    }
}