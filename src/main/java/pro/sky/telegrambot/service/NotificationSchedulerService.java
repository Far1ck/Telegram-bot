package pro.sky.telegrambot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@EnableScheduling
public class NotificationSchedulerService {
    @Autowired
    private NotificationTaskService notificationTaskService;

    @Scheduled(cron = "0 0/1 * * * *")
    public void checkNotifications() {
        LocalDateTime currentTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        notificationTaskService.sendNotifications(currentTime);
    }
}
