package io.github.stevankzt.weatherbot.weather.openmeteo;

import io.github.stevankzt.weatherbot.weather.WeatherService;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;
import io.github.stevankzt.weatherbot.weather.model.CurrentWeather;
import io.github.stevankzt.weatherbot.weather.model.DailyForecast;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

/**
 * Реализация {@link WeatherService} поверх бесплатного API
 * <a href="https://open-meteo.com/">Open-Meteo</a>. Ключ доступа не нужен.
 */
public class OpenMeteoWeatherService implements WeatherService {

    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String CURRENT_FIELDS =
            "temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m";
    private static final String DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min,"
            + "precipitation_probability_max,wind_speed_10m_max";
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient;
    private final OpenMeteoParser parser;

    public OpenMeteoWeatherService() {
        this(HttpClient.newBuilder().connectTimeout(TIMEOUT).build(), new OpenMeteoParser());
    }

    public OpenMeteoWeatherService(HttpClient httpClient, OpenMeteoParser parser) {
        this.httpClient = httpClient;
        this.parser = parser;
    }

    @Override
    public List<City> findCities(String query, int limit) throws WeatherServiceException {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Пустой запрос");
        }
        String url = GEOCODING_URL
                + "?name=" + URLEncoder.encode(query.strip(), StandardCharsets.UTF_8)
                + "&count=" + Math.max(1, limit)
                + "&language=ru&format=json";
        return parser.parseCities(get(url));
    }

    @Override
    public CurrentWeather getCurrentWeather(City city) throws WeatherServiceException {
        return parser.parseCurrentWeather(get(forecastUrl(city) + "&current=" + CURRENT_FIELDS));
    }

    @Override
    public List<DailyForecast> getDailyForecast(City city, int days) throws WeatherServiceException {
        if (days < 1 || days > MAX_FORECAST_DAYS) {
            throw new IllegalArgumentException("Число дней должно быть от 1 до " + MAX_FORECAST_DAYS);
        }
        String url = forecastUrl(city) + "&daily=" + DAILY_FIELDS + "&forecast_days=" + days;
        return parser.parseDailyForecast(get(url));
    }

    private String forecastUrl(City city) {
        return FORECAST_URL
                + String.format(Locale.ROOT, "?latitude=%.4f&longitude=%.4f", city.latitude(), city.longitude())
                + "&timezone=" + URLEncoder.encode(city.timezone(), StandardCharsets.UTF_8)
                + "&wind_speed_unit=ms";
    }

    private String get(String url) throws WeatherServiceException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new WeatherServiceException("Сервис погоды не ответил вовремя", e);
        } catch (IOException e) {
            throw new WeatherServiceException("Не удалось связаться с сервисом погоды", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherServiceException("Запрос к сервису погоды прерван", e);
        }
        if (response.statusCode() != 200) {
            throw new WeatherServiceException("Сервис погоды вернул код " + response.statusCode());
        }
        return response.body();
    }
}
