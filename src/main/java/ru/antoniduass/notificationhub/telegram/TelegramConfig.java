package ru.antoniduass.notificationhub.telegram;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.bots.DefaultAbsSender;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.bots.AbsSender;

@Configuration
public class TelegramConfig {
    @Value("${notification.telegram.bot-token}")
    private String botToken;

    @Bean
    public DefaultAbsSender telegramAbsSender() {
        DefaultBotOptions options = new DefaultBotOptions();

        return new DefaultAbsSender(options) {
            @Override
            public String getBotToken() {
                return botToken;
            }
        };
    }
}
