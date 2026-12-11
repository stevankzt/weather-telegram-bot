package io.github.stevankzt.weatherbot.weather.model;

import java.util.Arrays;

/**
 * Погодные условия по классификации WMO (коды погоды, которые возвращает Open-Meteo).
 */
public enum WeatherCondition {
    CLEAR("☀️", "ясно", 0),
    MAINLY_CLEAR("🌤", "преимущественно ясно", 1),
    PARTLY_CLOUDY("⛅", "переменная облачность", 2),
    OVERCAST("☁️", "пасмурно", 3),
    FOG("🌫", "туман", 45, 48),
    DRIZZLE("🌦", "морось", 51, 53, 55),
    FREEZING_DRIZZLE("🌧", "ледяная морось", 56, 57),
    RAIN("🌧", "дождь", 61, 63, 65),
    FREEZING_RAIN("🌧", "ледяной дождь", 66, 67),
    SNOW("🌨", "снег", 71, 73, 75),
    SNOW_GRAINS("🌨", "снежные зёрна", 77),
    RAIN_SHOWERS("🌦", "ливень", 80, 81, 82),
    SNOW_SHOWERS("🌨", "снегопад", 85, 86),
    THUNDERSTORM("⛈", "гроза", 95),
    THUNDERSTORM_WITH_HAIL("⛈", "гроза с градом", 96, 99),
    UNKNOWN("❔", "нет данных");

    private final String emoji;
    private final String description;
    private final int[] codes;

    WeatherCondition(String emoji, String description, int... codes) {
        this.emoji = emoji;
        this.description = description;
        this.codes = codes;
    }

    /**
     * Находит условия по коду WMO.
     *
     * @param code код погоды
     * @return подходящее значение или {@link #UNKNOWN}, если код неизвестен
     */
    public static WeatherCondition fromCode(int code) {
        for (WeatherCondition condition : values()) {
            if (Arrays.stream(condition.codes).anyMatch(c -> c == code)) {
                return condition;
            }
        }
        return UNKNOWN;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getDescription() {
        return description;
    }
}
