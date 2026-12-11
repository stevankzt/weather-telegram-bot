package io.github.stevankzt.weatherbot.bot.command;

import io.github.stevankzt.weatherbot.bot.BotReply;
import io.github.stevankzt.weatherbot.bot.format.WeatherFormatter;
import io.github.stevankzt.weatherbot.chat.ChatStateRepository;
import io.github.stevankzt.weatherbot.weather.WeatherService;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;
import io.github.stevankzt.weatherbot.weather.model.DailyForecast;

import java.util.List;

/**
 * Прогноз на неделю вперёд, начиная с сегодняшнего дня.
 */
public class WeekCommand extends CityWeatherCommand {

    static final int DAYS = 7;

    public WeekCommand(WeatherService weatherService, ChatStateRepository repository, WeatherFormatter formatter) {
        super(weatherService, repository, formatter);
    }

    @Override
    public String name() {
        return "week";
    }

    @Override
    public String description() {
        return "прогноз на 7 дней";
    }

    @Override
    protected BotReply forecast(City city) throws WeatherServiceException {
        List<DailyForecast> days = weatherService.getDailyForecast(city, DAYS);
        if (days.isEmpty()) {
            throw new WeatherServiceException("Сервис погоды вернул пустой прогноз");
        }
        return BotReply.of(formatter.formatWeek(city, days));
    }
}
