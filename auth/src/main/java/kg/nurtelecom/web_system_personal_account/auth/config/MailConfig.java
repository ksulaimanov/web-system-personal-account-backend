package kg.nurtelecom.web_system_personal_account.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailConfig {

    @Bean
    public JavaMailSender javaMailSender(
            @Value("${SMTP_HOST}") String host,
            @Value("${SMTP_PORT}") int port,
            @Value("${SMTP_USERNAME}") String username,
            @Value("${SMTP_PASSWORD}") String password,
            @Value("${SMTP_CONNECTION_TIMEOUT_MS:5000}") int connectionTimeout,
            @Value("${SMTP_TIMEOUT_MS:5000}") int timeout,
            @Value("${SMTP_WRITE_TIMEOUT_MS:5000}") int writeTimeout
    ) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(username);
        mailSender.setPassword(password);

        Properties properties = mailSender.getJavaMailProperties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.connectiontimeout", String.valueOf(connectionTimeout));
        properties.put("mail.smtp.timeout", String.valueOf(timeout));
        properties.put("mail.smtp.writetimeout", String.valueOf(writeTimeout));

        return mailSender;
    }
}