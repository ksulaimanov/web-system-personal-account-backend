package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.telegram.TelegramLinkService;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TelegramNotificationService implements NotificationService {

    private final TelegramClient telegramClient;
    private final TelegramLinkService telegramService;

    @Override
    public void sendOtp(String phone, AuthChannel channel, String code) {

        if (channel == AuthChannel.TELEGRAM) {
            return;
        }

        Optional<AuthUserEntity> userEntity = telegramService.findUserByPhone(phone);

        if (userEntity.isEmpty()) {
            return;
        }

        Optional<AuthUserTelegramEntity> telegramEntity = telegramService.findUserById(userEntity.get().getId());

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
            telegramClient.execute(reply);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }

    }
}
