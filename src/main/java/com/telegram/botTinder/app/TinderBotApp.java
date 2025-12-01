package com.telegram.botTinder.app;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.ArrayList;

@Component
public class TinderBotApp extends MultiSessionTelegramBot {

    public TinderBotApp(@Value("${telegram.bot.name}") String name, @Value("${telegram.bot.token}") String token) {
        super(name, token);
    }

    @Autowired
    private ChatGPTService chatGPT;

    private DialogMode currentDialogMode = null;

    private ArrayList<String> list = new ArrayList<>();

    private UserInfo me;

    private int questionCounter;

    @Override
    public void onUpdateEventReceived(Update update) {
        String message = getMessageText();

        if (message.equals("/start")) {
            currentDialogMode = DialogMode.MAIN;
            sendPhotoTextMessage("main", "Я твой ИИ помощник для знакомства в Tinder");
            String text = loadMessage("main");
            sendTextMessage(text);
            showMainMenu("главное меню бота", "/start",
                    "генерация Tinder-профиля", "/profile",
                    "сообщение для знакомства", "/opener",
                    "переписка от вашего имени", "/message",
                    "переписка со звездами", "/date",
                    "задать вопрос чату GPT", "/gpt");
            return;
        }

        if (message.equals("/gpt")) {
            currentDialogMode = DialogMode.GPT;
            sendPhotoTextMessage("gpt", "Напишите запрос ChatGPT");
            return;
        }

        if (message.equals("/date")) {
            currentDialogMode = DialogMode.DATE;
            sendPhotoTextMessage("date", "Выберите с кем хотите пообщаться\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25");
            sendTextButtonsMessage("Собеседник:",
                    "Ариана Гранде", "date_grande",
                    "Марго Робби", "date_robbie",
                    "Зендея", "date_zendaya",
                    "Райан Гослинг", "date_gosling",
                    "Том Харди", "date_hardy");
            return;
        }

        if (message.equals("/message")) {
            currentDialogMode = DialogMode.MESSAGE;
            sendTextButtonsMessage("Пришлите в чат вашу переписку", "Следующее сообщение", "message_next", "Пригласить на свидание", "message_date");
            return;
        }

        if (message.equals("/profile")) {
            currentDialogMode = DialogMode.PROFILE;
            sendPhotoTextMessage("profile", "Сообщите информацию о себе:");
            me = new UserInfo();
            questionCounter = 0;
            sendTextMessage("Как вас зовут?");
            return;
        }

        if (message.equals("/opener")) {
            currentDialogMode = DialogMode.OPENER;
            sendPhotoTextMessage("opener", "Пришлите информацию о человеке для знакомства");
            return;
        }

        if (currentDialogMode == DialogMode.MAIN && !isMessageCommand()){
            sendTextMessage("Пожалуйста, выберите команду!");
            return;
        }

        if (currentDialogMode == DialogMode.GPT && !isMessageCommand()) {
            String promt = loadPrompt("gpt");
            String answer = chatGPT.sendMessage(promt, message);
            sendTextMessage(answer);
            return;
        }

        if (currentDialogMode == DialogMode.DATE && !isMessageCommand()) {
            String query = getCallbackQueryButtonKey();
            switch (query) {
                case "date_grande":
                    chatGPT.setPrompt(loadPrompt(query));
                    sendPhotoMessage("date_grande");
                    sendTextMessage("Привет! Можешь написать мне");
                    break;
                case "date_robbie":
                    chatGPT.setPrompt(loadPrompt(query));
                    sendPhotoMessage("date_robbie");
                    sendTextMessage("Привет! Можешь написать мне");
                    break;
                case "date_zendaya":
                    chatGPT.setPrompt(loadPrompt(query));
                    sendPhotoMessage("date_zendaya");
                    sendTextMessage("Привет! Можешь написать мне");
                    break;
                case "date_gosling":
                    chatGPT.setPrompt(loadPrompt(query));
                    sendPhotoMessage("date_gosling");
                    sendTextMessage("Привет! Можешь написать мне");
                    break;
                case "date_hardy":
                    chatGPT.setPrompt(loadPrompt(query));
                    sendPhotoMessage("date_hardy");
                    sendTextMessage("Привет! Можешь написать мне");
                    break;
                default:
                    String answer = chatGPT.addMessage(message);
                    sendTextMessage(answer);
            }
            return;
        }

        if (currentDialogMode == DialogMode.MESSAGE && !isMessageCommand()) {
            String query = getCallbackQueryButtonKey();
            if (query.startsWith("message")) {
                String userChatHistory = String.join("\n\n", list);
                Message msg = sendTextMessage("Подождите секунду, ChatGPT думает...");
                String answer = chatGPT.sendMessage(loadPrompt(query), userChatHistory);
                updateTextMessage(msg, answer);
                return;
            }
            list.add(message);
            return;
        }

        if (currentDialogMode == DialogMode.PROFILE && !isMessageCommand()) {
            switch (questionCounter) {
                case 0:
                    me.setName(message);
                    sendTextMessage("Какого вы пола?");
                    questionCounter++;
                    return;
                case 1:
                    me.setSex(message);
                    sendTextMessage("Сколько вам лет?");
                    questionCounter++;
                    return;
                case 2:
                    me.setAge(message);
                    sendTextMessage("Из какого вы города?");
                    questionCounter++;
                    return;
                case 3:
                    me.setCity(message);
                    sendTextMessage("Где вы работаете или учитесь?");
                    questionCounter++;
                    return;
                case 4:
                    me.setOccupation(message);
                    sendTextMessage("Расскажите про свои хобби");
                    questionCounter++;
                    return;
                case 5:
                    me.setHobby(message);
                    sendTextMessage("Что в людях вы считаете привлекательным?");
                    questionCounter++;
                    return;
                case 6:
                    me.setHandsome(message);
                    sendTextMessage("Сколько вы зарабатываете?");
                    questionCounter++;
                    return;
                case 7:
                    me.setWealth(message);
                    sendTextMessage("Что вам не нравится в людях?");
                    questionCounter++;
                    return;
                case 8:
                    me.setAnnoys(message);
                    sendTextMessage("Какие у вас цели?");
                    questionCounter++;
                    return;
                case 9:
                    me.setGoals(message);
                    sendTextMessage("Спасибо, данные заполнены!");
                    questionCounter++;
                    Message msg = sendTextMessage("Подождите секунду, ChatGPT думает...");
                    String aboutMe = me.toString();
                    String answer = chatGPT.sendMessage(loadPrompt("profile"), aboutMe);
                    updateTextMessage(msg, answer);
                    return;
            }
            return;
        }

        if (currentDialogMode == DialogMode.OPENER && !isMessageCommand()) {
            String about = message;
            Message msg = sendTextMessage("Подождите секунду, ChatGPT думает...");
            String answer = chatGPT.sendMessage(loadPrompt("opener"), about);
            updateTextMessage(msg, answer);
            return;
        }
    }

    @PostConstruct
    public void init() throws TelegramApiException {
        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
        telegramBotsApi.registerBot(this);
    }
}
