package io.github.stevankzt.weatherbot.bot.command;

import io.github.stevankzt.weatherbot.bot.BotReply;
import io.github.stevankzt.weatherbot.bot.format.WeatherFormatter;
import io.github.stevankzt.weatherbot.chat.ChatStateRepository;
import io.github.stevankzt.weatherbot.weather.WeatherService;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;

import java.util.List;
import java.util.Optional;

/**
 * Основа команд, которые показывают погоду в городе. Город берётся из аргумента
 * команды, а если аргумента нет — из выбранного в чате через {@code /city}.
 */
public abstract class CityWeatherCommand implements Command {

    protected final WeatherService weatherService;
    protected final WeatherFormatter formatter;
    private final ChatStateRepository repository;

    protected CityWeatherCommand(WeatherService weatherService, ChatStateRepository repository,
                                 WeatherFormatter formatter) {
        this.weatherService = weatherService;
        this.repository = repository;
        this.formatter = formatter;
    }

    @Override
    public String usage() {
        return "/" + name() + " [город]";
    }

    @Override
    public final BotReply execute(long chatId, String argument) throws WeatherServiceException {
        if (argument.isEmpty()) {
            Optional<City> saved = repository.findCity(chatId);
            if (saved.isEmpty()) {
                return BotReply.of("Сначала выберите город: /city Москва\n"
                        + "Или укажите его в команде: /" + name() + " Москва");
            }
            return forecast(saved.get());
        }

        Optional<String> error = CityCommand.validateQuery(argument);
        if (error.isPresent()) {
            return BotReply.of(error.get());
        }
        List<City> found = weatherService.findCities(argument, 1);
        if (found.isEmpty()) {
            return BotReply.of("Город «" + WeatherFormatter.escape(argument) + "» не найден.");
        }
        return forecast(found.get(0));
    }

    /**
     * Получает и оформляет погоду для найденного города.
     *
     * @param city город
     * @return ответ пользователю
     * @throws WeatherServiceException если не удалось получить данные о погоде
     */
    protected abstract BotReply forecast(City city) throws WeatherServiceException;
}
