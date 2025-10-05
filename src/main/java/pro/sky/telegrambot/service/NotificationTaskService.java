package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationTaskService {
    @Autowired
    private NotificationTaskRepository notificationTaskRepository;
    @Autowired
    private TelegramBot telegramBot;
    private final Pattern pattern = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

    public void saveNotificationTask(Long chatId, String message) {
        NotificationTask notificationTask;
        Matcher matcher = pattern.matcher(message);
        if (matcher.matches()) {
            String messageText = matcher.group(3);
            LocalDateTime dateAndTime = LocalDateTime.parse(matcher.group(1),
                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            notificationTask = new NotificationTask(chatId, messageText, dateAndTime);
        } else {
            throw new IllegalArgumentException("Ожидается ДД.ММ.ГГГГ ЧЧ:ММ <Текст>");
        }
        notificationTaskRepository.save(notificationTask);
    }

    public void sendNotifications(LocalDateTime currentTime) {
        List<NotificationTask> notificationTasks = notificationTaskRepository
                .findAllByNotificationDateTime(currentTime);
        notificationTasks.forEach(task -> {
            SendMessage sendMessage = new SendMessage(task.getChatId(), task.getMessage());
            telegramBot.execute(sendMessage);
            notificationTaskRepository.delete(task);
        });
    }
}
