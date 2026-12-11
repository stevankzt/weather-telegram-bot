package io.github.stevankzt.weatherbot.weather.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Прогноз погоды на один день.
 *
 * @param date                     дата по местному времени
 * @param minTemperature           минимальная температура, °C
 * @param maxTemperature           максимальная температура, °C
 * @param precipitationProbability вероятность осадков, %
 * @param maxWindSpeed             максимальная скорость ветра, м/с
 * @param condition                преобладающие погодные условия
 */
public record DailyForecast(LocalDate date, double minTemperature, double maxTemperature,
                            int precipitationProbability, double maxWindSpeed,
                            WeatherCondition condition) {

    public DailyForecast {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(condition, "condition");
    }
}
