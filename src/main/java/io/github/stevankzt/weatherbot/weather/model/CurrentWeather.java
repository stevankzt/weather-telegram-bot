package io.github.stevankzt.weatherbot.weather.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Погода в момент последнего измерения.
 *
 * @param time                время измерения по местному времени
 * @param temperature         температура воздуха, °C
 * @param apparentTemperature ощущаемая температура, °C
 * @param humidity            относительная влажность, %
 * @param windSpeed           скорость ветра, м/с
 * @param condition           погодные условия
 */
public record CurrentWeather(LocalDateTime time, double temperature, double apparentTemperature,
                             int humidity, double windSpeed, WeatherCondition condition) {

    public CurrentWeather {
        Objects.requireNonNull(time, "time");
        Objects.requireNonNull(condition, "condition");
    }
}
