package kg.nurtelecom.web_system_personal_account.auth.config;

import kg.nurtelecom.web_system_personal_account.auth.telegram.TelegramOtpBot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Configuration
public class TelegramConfig {

    @Bean
    public TelegramClient telegramClient(@Value("${spring.telegram.bot.api}") String botToken) {
        return new OkHttpTelegramClient(botToken);
    }

    @Bean
    public TelegramBotsLongPollingApplication telegramBotsApplication(TelegramOtpBot bot,
                                                                      @Value("${spring.telegram.bot.api}") String botToken) throws Exception {
        TelegramBotsLongPollingApplication application = new TelegramBotsLongPollingApplication();
        application.registerBot(botToken, bot);

        return application;
    }
}
