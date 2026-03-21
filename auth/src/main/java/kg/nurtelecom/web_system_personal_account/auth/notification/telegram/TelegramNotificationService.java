package kg.nurtelecom.web_system_personal_account.auth.notification.telegram;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationService;
import kg.nurtelecom.web_system_personal_account.auth.telegram.TelegramLinkService;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramNotificationService implements NotificationService {

    private final TelegramClient telegramClient;
    private final TelegramLinkService telegramService;

    @Override
    public AuthChannel getChannel() {
        return AuthChannel.TELEGRAM;
    }

    @Override
    public void sendOtp(String phone, String code) {
        String traceId = resolveTraceId();

        Optional<AuthUserEntity> userEntity = this.telegramService.findUserByPhone(phone);
        if (userEntity.isEmpty()) {
            return;
        }

        Optional<AuthUserTelegramEntity> telegramEntity =
                this.telegramService.findUserById(userEntity.get().getId());

        if (telegramEntity.isEmpty()) {
            return;
        }

        Long chatId = telegramEntity.get().getChatId();

        SendMessage reply = SendMessage.builder()
                .chatId(chatId)
                .text("Ваш код подтверждения: " + "<code>" + code + "</code>\n"
                        + "\nНажав на код, вы скопируете его \uD83D\uDCDD")
                .parseMode("HTML")
                .build();

        try {
            this.telegramClient.execute(reply);
        } catch (TelegramApiException exception) {
            log.warn(
                    "traceId={} channel={} destination={} status=failed errorCode={}",
                    traceId,
                    AuthChannel.TELEGRAM,
                    phone,
                    NotificationErrorCode.DELIVERY_FAILED,
                    exception
            );

            throw new NotificationException(
                    NotificationErrorCode.DELIVERY_FAILED,
                    "Otp delivery failed",
                    traceId,
                    exception
            );
        }
    }

    private String resolveTraceId() {
        String traceId = MDC.get("traceId");
        return traceId != null ? traceId : UUID.randomUUID().toString();
    }
}