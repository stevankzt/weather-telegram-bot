package io.github.stevankzt.weatherbot.weather.openmeteo;

import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;
import io.github.stevankzt.weatherbot.weather.model.CurrentWeather;
import io.github.stevankzt.weatherbot.weather.model.DailyForecast;
import io.github.stevankzt.weatherbot.weather.model.WeatherCondition;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenMeteoParserTest {

    private final OpenMeteoParser parser = new OpenMeteoParser();

    @Test
    void parsesCities() throws WeatherServiceException {
        String json = """
                {"results":[{"id":1486209,"name":"Екатеринбург","latitude":56.85733,
                "longitude":60.61529,"timezone":"Asia/Yekaterinburg","country":"Россия",
                "admin1":"Свердловская Область"}]}""";

        List<City> cities = parser.parseCities(json);

        assertEquals(1, cities.size());
        City city = cities.get(0);
        assertEquals(1486209, city.id());
        assertEquals("Екатеринбург, Свердловская Область, Россия", city.displayName());
        assertEquals("Asia/Yekaterinburg", city.timezone());
    }

    @Test
    void returnsEmptyListWhenNothingFound() throws WeatherServiceException {
        assertTrue(parser.parseCities("{\"generationtime_ms\":0.2}").isEmpty());
    }

    @Test
    void parsesCurrentWeather() throws WeatherServiceException {
        String json = """
                {"current":{"time":"2026-12-11T15:45","temperature_2m":-10.3,
                "apparent_temperature":-15.2,"relative_humidity_2m":89,"weather_code":71,
                "wind_speed_10m":2.88}}""";

        CurrentWeather weather = parser.parseCurrentWeather(json);

        assertEquals(-10.3, weather.temperature());
        assertEquals(89, weather.humidity());
        assertEquals(WeatherCondition.SNOW, weather.condition());
    }

    @Test
    void parsesDailyForecast() throws WeatherServiceException {
        String json = """
                {"daily":{"time":["2026-12-11","2026-12-12"],"weather_code":[3,null],
                "temperature_2m_max":[-10.3,-10.9],"temperature_2m_min":[-14.0,-16.1],
                "precipitation_probability_max":[20,null],"wind_speed_10m_max":[4.1,3.0]}}""";

        List<DailyForecast> forecast = parser.parseDailyForecast(json);

        assertEquals(2, forecast.size());
        assertEquals(LocalDate.of(2026, 12, 12), forecast.get(1).date());
        assertEquals(WeatherCondition.OVERCAST, forecast.get(0).condition());
        assertEquals(WeatherCondition.UNKNOWN, forecast.get(1).condition());
        assertEquals(0, forecast.get(1).precipitationProbability());
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(WeatherServiceException.class, () -> parser.parseCities("<html>error</html>"));
    }

    @Test
    void rejectsMissingFields() {
        assertThrows(WeatherServiceException.class,
                () -> parser.parseCurrentWeather("{\"current\":{\"time\":\"2026-12-11T15:45\"}}"));
        assertThrows(WeatherServiceException.class, () -> parser.parseDailyForecast("{}"));
    }

    @Test
    void rejectsArraysOfDifferentLength() {
        String json = """
                {"daily":{"time":["2026-12-11","2026-12-12"],"weather_code":[3],
                "temperature_2m_max":[1,2],"temperature_2m_min":[0,1],
                "precipitation_probability_max":[0,0],"wind_speed_10m_max":[1,1]}}""";

        assertThrows(WeatherServiceException.class, () -> parser.parseDailyForecast(json));
    }
}
