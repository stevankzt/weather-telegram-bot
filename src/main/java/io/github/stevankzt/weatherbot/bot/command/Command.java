package io.github.stevankzt.weatherbot.bot.command;

import io.github.stevankzt.weatherbot.bot.BotReply;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;

/**
 * Команда бота, например {@code /now}.
 */
public interface Command {

    /**
     * Возвращает имя команды без косой черты.
     *
     * @return имя, например {@code now}
     */
    String name();

    /**
     * Возвращает пример вызова для справки.
     *
     * @return пример, например {@code /now [город]}
     */
    String usage();

    /**
     * Возвращает краткое описание для справки.
     *
     * @return описание
     */
    String description();

    /**
     * Выполняет команду.
     *
     * @param chatId   идентификатор чата
     * @param argument текст после имени команды, без пробелов по краям; может быть пустым
     * @return ответ пользователю
     * @throws WeatherServiceException если не удалось получить данные о погоде
     */
    BotReply execute(long chatId, String argument) throws WeatherServiceException;
}
