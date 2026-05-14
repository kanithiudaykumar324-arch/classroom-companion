package com.sim.classroom_companion.bot;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
@RequiredArgsConstructor
public class BotConfig {

    private final ClassroomBot classroomBot;

    @PostConstruct
    public void registerBot() {

        try {

            TelegramBotsApi botsApi =
                    new TelegramBotsApi(DefaultBotSession.class);

            botsApi.registerBot(classroomBot);

            System.out.println("BOT STARTED SUCCESSFULLY");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
