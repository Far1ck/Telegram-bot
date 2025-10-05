package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.service.NotificationTaskService;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;
    @Autowired
    private NotificationTaskService notificationTaskService;


    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            Long chatId = update.message().chat().id();
            String message = update.message().text();
            if(message.equals("/start")) {
                sendMessage(chatId,
                        "Привет! Я бот-планировщик!\n"
                                + "Опиши событие или мероприятие в формате ДД.ММ.ГГГГ ЧЧ:ММ <Текст> и я напомню тебе о нем!");
            } else {
                try {
                    notificationTaskService.saveNotificationTask(chatId, message);
                    sendMessage(chatId, "Принято!");
                } catch (IllegalArgumentException e) {
                    sendMessage(chatId, "Ошибка: " + e.getMessage());
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private void sendMessage(Long chatId, String message) {
        SendMessage sendMessage = new SendMessage(chatId,
                message);
        telegramBot.execute(sendMessage);
    }

}
