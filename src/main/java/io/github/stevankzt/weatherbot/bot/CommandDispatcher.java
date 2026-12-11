package io.github.stevankzt.weatherbot.bot;

import io.github.stevankzt.weatherbot.bot.command.CityCommand;
import io.github.stevankzt.weatherbot.bot.command.Command;
import io.github.stevankzt.weatherbot.bot.command.CommandRegistry;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Принимает текст сообщения или данные inline-кнопки, выбирает команду
 * и превращает любые ошибки в понятный пользователю ответ.
 */
public class CommandDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(CommandDispatcher.class);

    private final CommandRegistry registry;
    private final CityCommand cityCommand;

    public CommandDispatcher(CommandRegistry registry, CityCommand cityCommand) {
        this.registry = registry;
        this.cityCommand = cityCommand;
    }

    /**
     * Обрабатывает текстовое сообщение. Поддерживаются команды вида
     * {@code /name аргумент} (в том числе {@code /name@bot_username}),
     * надписи кнопок главного меню и просто название города.
     *
     * @param chatId идентификатор чата
     * @param text   текст сообщения
     * @return ответ пользователю
     */
    public BotReply handleText(long chatId, String text) {
        String message = text == null ? "" : text.strip();
        if (message.isEmpty()) {
            return BotReply.of("Отправьте команду или название города. Список команд: /help");
        }

        Optional<String> menuCommand = MainMenu.commandFor(message);
        if (menuCommand.isPresent()) {
            return run(menuCommand.get(), chatId, "");
        }
        if (!message.startsWith("/")) {
            return run(cityCommand.name(), chatId, message);
        }

        String[] parts = message.substring(1).split("\\s+", 2);
        String name = parts[0];
        int mention = name.indexOf('@');
        if (mention >= 0) {
            name = name.substring(0, mention);
        }
        String argument = parts.length > 1 ? parts[1].strip() : "";
        return run(name, chatId, argument);
    }

    /**
     * Обрабатывает нажатие inline-кнопки.
     *
     * @param chatId идентификатор чата
     * @param data   данные кнопки
     * @return ответ пользователю
     */
    public BotReply handleCallback(long chatId, String data) {
        if (data != null && data.startsWith(CityCommand.CALLBACK_PREFIX)) {
            return cityCommand.onChoice(chatId, data);
        }
        return BotReply.of("Эта кнопка больше не поддерживается.");
    }

    private BotReply run(String name, long chatId, String argument) {
        Optional<Command> command = registry.find(name);
        if (command.isEmpty()) {
            return BotReply.of("Неизвестная команда. Список команд: /help");
        }
        try {
            return command.get().execute(chatId, argument);
        } catch (WeatherServiceException e) {
            LOG.warn("Ошибка сервиса погоды при выполнении /{}: {}", name, e.getMessage());
            return BotReply.of("⚠️ Не удалось получить данные о погоде: " + e.getMessage()
                    + ".\nПопробуйте ещё раз чуть позже.");
        } catch (RuntimeException e) {
            LOG.error("Непредвиденная ошибка при выполнении /{}", name, e);
            return BotReply.of("⚠️ Что-то пошло не так. Попробуйте ещё раз.");
        }
    }
}
