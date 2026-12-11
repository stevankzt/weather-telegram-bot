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
 * Прогноз на один день с заданным смещением от сегодняшнего:
 * 0 — сегодня ({@code /today}), 1 — завтра ({@code /tomorrow}).
 */
public class DayForecastCommand extends CityWeatherCommand {

    private final String name;
    private final String title;
    private final int dayOffset;

    /**
     * Создаёт команду прогноза на день.
     *
     * @param name           имя команды
     * @param title          заголовок дня в ответе, например «Сегодня»
     * @param dayOffset      номер дня, начиная с сегодняшнего (0)
     * @param weatherService источник погоды
     * @param repository     состояние чатов
     * @param formatter      оформление ответа
     */
    public DayForecastCommand(String name, String title, int dayOffset, WeatherService weatherService,
                              ChatStateRepository repository, WeatherFormatter formatter) {
        super(weatherService, repository, formatter);
        if (dayOffset < 0 || dayOffset >= WeatherService.MAX_FORECAST_DAYS) {
            throw new IllegalArgumentException("Недопустимый номер дня: " + dayOffset);
        }
        this.name = name;
        this.title = title;
        this.dayOffset = dayOffset;
    }

    /**
     * Создаёт команду {@code /today}.
     *
     * @param service    источник погоды
     * @param repository состояние чатов
     * @param formatter  оформление ответа
     * @return команда
     */
    public static DayForecastCommand today(WeatherService service, ChatStateRepository repository,
                                           WeatherFormatter formatter) {
        return new DayForecastCommand("today", "Сегодня", 0, service, repository, formatter);
    }

    /**
     * Создаёт команду {@code /tomorrow}.
     *
     * @param service    источник погоды
     * @param repository состояние чатов
     * @param formatter  оформление ответа
     * @return команда
     */
    public static DayForecastCommand tomorrow(WeatherService service, ChatStateRepository repository,
                                              WeatherFormatter formatter) {
        return new DayForecastCommand("tomorrow", "Завтра", 1, service, repository, formatter);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String description() {
        return "прогноз на " + title.toLowerCase();
    }

    @Override
    protected BotReply forecast(City city) throws WeatherServiceException {
        List<DailyForecast> days = weatherService.getDailyForecast(city, dayOffset + 1);
        if (days.size() <= dayOffset) {
            throw new WeatherServiceException("Сервис погоды вернул неполный прогноз");
        }
        return BotReply.of(formatter.formatDay(city, title, days.get(dayOffset)));
    }
}
