package io.github.stevankzt.weatherbot.weather.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeatherConditionTest {

    @Test
    void mapsKnownCodes() {
        assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromCode(0));
        assertEquals(WeatherCondition.FOG, WeatherCondition.fromCode(48));
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromCode(63));
        assertEquals(WeatherCondition.THUNDERSTORM_WITH_HAIL, WeatherCondition.fromCode(99));
    }

    @Test
    void mapsUnknownCodeToUnknown() {
        assertEquals(WeatherCondition.UNKNOWN, WeatherCondition.fromCode(42));
        assertEquals(WeatherCondition.UNKNOWN, WeatherCondition.fromCode(-1));
    }
}
