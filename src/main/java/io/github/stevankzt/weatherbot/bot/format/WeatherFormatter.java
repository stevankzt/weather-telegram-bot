package io.github.stevankzt.weatherbot.bot.format;

import io.github.stevankzt.weatherbot.weather.model.City;
import io.github.stevankzt.weatherbot.weather.model.CurrentWeather;
import io.github.stevankzt.weatherbot.weather.model.DailyForecast;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Формирует текст ответов с погодой в разметке HTML, которую понимает Telegram.
 */
public class WeatherFormatter {

    private static final Locale RUSSIAN = Locale.forLanguageTag("ru");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EE, d MMMM", RUSSIAN);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", RUSSIAN);

    /**
     * Описывает текущую погоду.
     *
     * @param city    город
     * @param weather текущая погода
     * @return текст сообщения
     */
    public String formatCurrent(City city, CurrentWeather weather) {
        return "<b>" + escape(city.displayName()) + "</b>\n"
                + "Сейчас (" + weather.time().format(TIME_FORMAT) + "): "
                + weather.condition().getEmoji() + " " + weather.condition().getDescription() + "\n"
                + "🌡 " + temperature(weather.temperature())
                + ", ощущается как " + temperature(weather.apparentTemperature()) + "\n"
                + "💧 Влажность: " + weather.humidity() + "%\n"
                + "💨 Ветер: " + wind(weather.windSpeed());
    }

    /**
     * Описывает прогноз на один день.
     *
     * @param city  город
     * @param title заголовок, например «Сегодня»
     * @param day   прогноз
     * @return текст сообщения
     */
    public String formatDay(City city, String title, DailyForecast day) {
        return "<b>" + escape(city.displayName()) + "</b>\n"
                + title + ", " + day.date().format(DAY_FORMAT) + ": "
                + day.condition().getEmoji() + " " + day.condition().getDescription() + "\n"
                + "🌡 от " + temperature(day.minTemperature()) + " до " + temperature(day.maxTemperature()) + "\n"
                + "☔ Вероятность осадков: " + day.precipitationProbability() + "%\n"
                + "💨 Ветер до " + wind(day.maxWindSpeed());
    }

    /**
     * Описывает прогноз на несколько дней, по строке на день.
     *
     * @param city     город
     * @param forecast прогноз по дням
     * @return текст сообщения
     */
    public String formatWeek(City city, List<DailyForecast> forecast) {
        StringBuilder text = new StringBuilder("<b>")
                .append(escape(city.displayName()))
                .append("</b>\nПрогноз на ").append(forecast.size()).append(" дн.:\n");
        for (DailyForecast day : forecast) {
            text.append('\n')
                    .append(day.condition().getEmoji()).append(' ')
                    .append(day.date().format(DAY_FORMAT)).append(": ")
                    .append(temperature(day.minTemperature())).append(" … ")
                    .append(temperature(day.maxTemperature())).append(", ")
                    .append(day.condition().getDescription())
                    .append(", осадки ").append(day.precipitationProbability()).append('%');
        }
        return text.toString();
    }

    /**
     * Экранирует символы, которые имеют особый смысл в HTML-разметке Telegram.
     *
     * @param text исходный текст
     * @return безопасный текст
     */
    public static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String temperature(double value) {
        long rounded = Math.round(value);
        return (rounded > 0 ? "+" : "") + rounded + "°C";
    }

    private String wind(double speed) {
        return String.format(RUSSIAN, "%.1f м/с", speed);
    }
}
