package kg.nurtelecom.web_system_personal_account.auth.telegram;

import kg.nurtelecom.web_system_personal_account.auth.service.NormalizePhoneService;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

@Component
@Log4j2
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.telegram.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class TelegramOtpBot implements LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient telegramClient;
    private final TelegramLinkService telegramLinkService;
    private final NormalizePhoneService normalizePhoneService;

    @Override
    public void consume(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        Message message = update.getMessage();
        long chatId = message.getChatId();

        if (message.hasContact()) {
            sendLinkSuccessMessage(message, chatId);
            return;
        }
        if (message.hasText()) {
            sendInstructionMessage(message,chatId);
        }
    }

    private ReplyKeyboardMarkup sharePhoneKeyboard() {
        KeyboardButton startButton = KeyboardButton.builder()
                .text("Инструкция")
                .build();

        KeyboardButton shareButton = KeyboardButton.builder()
                .text("Привязать")
                .requestContact(true)
                .build();

        KeyboardRow row = new KeyboardRow();
        row.add(startButton);
        row.add(shareButton);
        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(row))
                .resizeKeyboard(true)
                .oneTimeKeyboard(false)
                .isPersistent(true)
                .build();
    }

    public void sendInstructionMessage(Message message, long chatId) {
        String text = message.getText();
        if ("/start".equals(text) || "Инструкция".equals(text)) {
            SendMessage ask = SendMessage.builder()
                    .chatId(chatId)
                    .text("Для привязки телеграма, нажмите кнопку <pre>Привязать</pre>ниже \uD83D\uDC47")
                    .parseMode("HTML")
                    .replyMarkup(sharePhoneKeyboard())
                    .build();
            try {
                telegramClient.execute(ask);
            } catch (TelegramApiException ex) {
                log.error("Can't send instruction message", ex);
            }
        }
    }

    public void sendLinkSuccessMessage(Message message, long chatId) {
        String phoneNumber = message.getContact().getPhoneNumber();
        String normalizedPhoneNumber = normalizePhoneService.normalizePhone(phoneNumber);
        telegramLinkService.linkTelegramToUser(normalizedPhoneNumber, chatId);

        SendMessage reply = SendMessage.builder()
                .chatId(chatId)
                .text("""
                        Вы успешно привязали телеграм\uD83E\uDD16\s
                        
                        Вернитесь на сайт и нажмите кнопку <pre>Получить код</pre>""")
                .parseMode("HTML")
                .build();
        try {
            telegramClient.execute(reply);
        } catch (TelegramApiException ex) {
            log.error("Can't send success message", ex);
        }
    }
}