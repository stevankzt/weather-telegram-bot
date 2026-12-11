package io.github.stevankzt.weatherbot.telegram;

import io.github.stevankzt.weatherbot.bot.BotReply;
import io.github.stevankzt.weatherbot.bot.CommandDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/**
 * Получает обновления Telegram через long polling, передаёт их диспетчеру
 * команд и отправляет ответы.
 */
public class WeatherTelegramBot implements LongPollingSingleThreadUpdateConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(WeatherTelegramBot.class);

    private final TelegramClient client;
    private final CommandDispatcher dispatcher;
    private final TelegramReplyMapper mapper;

    public WeatherTelegramBot(TelegramClient client, CommandDispatcher dispatcher, TelegramReplyMapper mapper) {
        this.client = client;
        this.dispatcher = dispatcher;
        this.mapper = mapper;
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage()) {
            onMessage(update.getMessage());
        } else if (update.hasCallbackQuery()) {
            onCallback(update.getCallbackQuery());
        }
    }

    private void onMessage(Message message) {
        long chatId = message.getChatId();
        if (message.getFrom() != null && Boolean.TRUE.equals(message.getFrom().getIsBot())) {
            return;
        }
        BotReply reply = message.hasText()
                ? dispatcher.handleText(chatId, message.getText())
                : BotReply.of("Я понимаю только текст. Список команд: /help");
        send(chatId, reply);
    }

    private void onCallback(CallbackQuery callback) {
        try {
            client.execute(new AnswerCallbackQuery(callback.getId()));
        } catch (TelegramApiException e) {
            LOG.warn("Не удалось подтвердить нажатие кнопки: {}", e.getMessage());
        }
        if (callback.getMessage() == null) {
            return;
        }
        long chatId = callback.getMessage().getChatId();
        send(chatId, dispatcher.handleCallback(chatId, callback.getData()));
    }

    private void send(long chatId, BotReply reply) {
        try {
            client.execute(mapper.toSendMessage(chatId, reply));
        } catch (TelegramApiException e) {
            LOG.error("Не удалось отправить сообщение в чат {}", chatId, e);
        }
    }
}
