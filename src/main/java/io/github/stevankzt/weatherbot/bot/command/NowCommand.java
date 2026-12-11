package io.github.stevankzt.weatherbot.bot.command;

import io.github.stevankzt.weatherbot.bot.BotReply;
import io.github.stevankzt.weatherbot.bot.format.WeatherFormatter;
import io.github.stevankzt.weatherbot.chat.ChatStateRepository;
import io.github.stevankzt.weatherbot.weather.WeatherService;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;

/**
 * Текущая погода.
 */
public class NowCommand extends CityWeatherCommand {

    public NowCommand(WeatherService weatherService, ChatStateRepository repository, WeatherFormatter formatter) {
        super(weatherService, repository, formatter);
    }

    @Override
    public String name() {
        return "now";
    }

    @Override
    public String description() {
        return "погода сейчас";
    }

    @Override
    protected BotReply forecast(City city) throws WeatherServiceException {
        return BotReply.of(formatter.formatCurrent(city, weatherService.getCurrentWeather(city)));
    }
}
