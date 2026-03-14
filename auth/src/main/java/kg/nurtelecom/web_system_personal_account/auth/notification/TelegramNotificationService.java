package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.telegram.TelegramLinkService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.telegram.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class TelegramNotificationService implements OtpSender {

    private static final Logger log = LoggerFactory.getLogger(TelegramNotificationService.class);

    private final TelegramClient telegramClient;
    private final TelegramLinkService telegramService;

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.TELEGRAM;
    }

    @Override
    public SendResult sendOtp(String destination, String otp, Map<String, Object> meta) {
        String traceId = this.resolveTraceId(meta);

        Optional<AuthUserEntity> userEntity = this.telegramService.findUserByPhone(destination);
        if (userEntity.isEmpty()) {
            log.warn(
                    "traceId={} action=telegram_otp_send result=FAILED_PERMANENT channel={} destination={}",
                    traceId,
                    this.getChannel(),
                    destination
            );
            return SendResult.FAILED_PERMANENT;
        }

        Optional<AuthUserTelegramEntity> telegramEntity =
                this.telegramService.findUserById(userEntity.get().getId());

        if (telegramEntity.isEmpty()) {
            log.warn(
                    "traceId={} action=telegram_otp_send result=FAILED_PERMANENT channel={} destination={}",
                    traceId,
                    this.getChannel(),
                    destination
            );
            return SendResult.FAILED_PERMANENT;
        }

        Long chatId = telegramEntity.get().getChatId();

        SendMessage reply = SendMessage.builder()
                .chatId(chatId)
                .text("Ваш код подтверждения: " + "<code>" + otp + "</code>\n"
                        + "\nНажав на код, вы скопируете его \uD83D\uDCDD")
                .parseMode("HTML")
                .build();

        try {
            this.telegramClient.execute(reply);

            log.info(
                    "traceId={} action=telegram_otp_send result=SENT channel={} chatId={}",
                    traceId,
                    this.getChannel(),
                    chatId
            );
            return SendResult.SENT;
        } catch (TelegramApiException exception) {
            log.warn(
                    "traceId={} action=telegram_otp_send result=FAILED_TEMPORARY channel={} chatId={} errorClass={}",
                    traceId,
                    this.getChannel(),
                    chatId,
                    exception.getClass().getSimpleName()
            );
            return SendResult.FAILED_TEMPORARY;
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

        return "unknown";
    }
}