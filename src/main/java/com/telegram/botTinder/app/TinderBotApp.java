package com.telegram.botTinder.app;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
public class TinderBotApp extends MultiSessionTelegramBot {

    public TinderBotApp(@Value("${telegram.bot.name}") String name, @Value("${telegram.bot.token}") String token) {
        super(name, token);
    }

    @Autowired
    private ChatGPTService chatGPT;

    @Override
    public void onUpdateEventReceived(Update update) {
        String message = getMessageText();

        if (message.equals("/start")){
            sendPhotoTextMessage("main", "Я твой ИИ помощник для знакомства в Tinder");
            String text = loadMessage("main");
            sendTextMessage(text);
            return;
        }

        if (message.equals("/gpt")){

        }
    }

    @PostConstruct
    public void init() throws TelegramApiException {
        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
        telegramBotsApi.registerBot(this);
    }
}
