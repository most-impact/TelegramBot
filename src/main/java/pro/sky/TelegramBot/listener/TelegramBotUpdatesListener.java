package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    private final Pattern pattern = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            if (update.message() != null && update.message().text() != null) {
                Long chatId = update.message().chat().id();
                String text = update.message().text();
                Matcher matcher = pattern.matcher(text);

                if ("/start".equals(text)) {
                    SendMessage message = new SendMessage(chatId, "Привет! Я помогу тебе планировать задачи. Отправь их в формате: 01.01.2025 20:00 Сделать домашнюю работу");
                    telegramBot.execute(message);
                } else if (matcher.matches()) {
                    try {
                        String datePart = matcher.group(1);
                        String taskMessage = matcher.group(3);
                        LocalDateTime dateTime = LocalDateTime.parse(datePart, dateTimeFormatter);

                        NotificationTask task = new NotificationTask(chatId, taskMessage, dateTime);
                        notificationTaskRepository.save(task);

                        telegramBot.execute(new SendMessage(chatId, "Напоминание успешно запланировано!"));
                    } catch (Exception e) {
                        logger.error("Error saving task", e);
                        telegramBot.execute(new SendMessage(chatId, "Ошибка при сохранении напоминания. Проверьте формат даты."));
                    }
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

}
