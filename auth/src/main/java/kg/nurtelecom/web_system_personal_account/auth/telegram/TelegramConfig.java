package kg.nurtelecom.web_system_personal_account.auth.telegram;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;

@Configuration
@ConditionalOnProperty(
        name = "app.telegram.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class TelegramConfig {


    @Bean
    public TelegramClient telegramClient(
            @Value("${app.bot.api}") String botToken
    ) {
        return new OkHttpTelegramClient(botToken);
    }

    @Bean
    public TelegramBotsLongPollingApplication telegramBotsApplication(
            TelegramOtpBot bot,
            @Value("${app.bot.api}") String botToken
    ) throws Exception {

        TelegramBotsLongPollingApplication application =
                new TelegramBotsLongPollingApplication();

        application.registerBot(botToken, bot);

        return application;
    }
}
