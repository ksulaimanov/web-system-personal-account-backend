package kg.nurtelecom.web_system_personal_account.notification.telegram;


import kg.nurtelecom.web_system_personal_account.notification.service.TelegramLinkService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

@Component
public class TelegramOtpBot implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;
    private final TelegramLinkService telegramLinkService;
    private final String apiKey;

    public TelegramOtpBot(
            TelegramClient telegramClient,
            TelegramLinkService telegramLinkService,
            @Value("${app.bot.api}") String apiKey
    ) {
        this.telegramClient = telegramClient;
        this.telegramLinkService = telegramLinkService;
        this.apiKey = apiKey;
    }

    public String getBotToken() {
        return apiKey;
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        Message message = update.getMessage();
        long chatId = message.getChatId();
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
}