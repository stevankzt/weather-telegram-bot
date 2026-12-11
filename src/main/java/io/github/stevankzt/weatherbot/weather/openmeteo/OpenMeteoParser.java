package io.github.stevankzt.weatherbot.weather.openmeteo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;
import io.github.stevankzt.weatherbot.weather.model.CurrentWeather;
import io.github.stevankzt.weatherbot.weather.model.DailyForecast;
import io.github.stevankzt.weatherbot.weather.model.WeatherCondition;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Превращает JSON-ответы Open-Meteo в объекты модели.
 * Любое расхождение с ожидаемым форматом приводит к {@link WeatherServiceException}.
 */
public class OpenMeteoParser {

    /**
     * Разбирает ответ геокодера.
     *
     * @param json тело ответа
     * @return найденные места; пустой список, если поле {@code results} отсутствует
     * @throws WeatherServiceException если ответ не соответствует формату
     */
    public List<City> parseCities(String json) throws WeatherServiceException {
        JsonObject root = parseObject(json);
        JsonElement results = root.get("results");
        if (results == null || results.isJsonNull()) {
            return List.of();
        }
        if (!results.isJsonArray()) {
            throw formatError("поле results не является массивом");
        }
        List<City> cities = new ArrayList<>();
        for (JsonElement element : results.getAsJsonArray()) {
            if (!element.isJsonObject()) {
                throw formatError("элемент results не является объектом");
            }
            JsonObject item = element.getAsJsonObject();
            cities.add(new City(
                    requireNumber(item, "id").longValue(),
                    requireString(item, "name"),
                    optionalString(item, "admin1"),
                    optionalString(item, "country"),
                    requireNumber(item, "latitude").doubleValue(),
                    requireNumber(item, "longitude").doubleValue(),
                    optionalString(item, "timezone")));
        }
        return cities;
    }

    /**
     * Разбирает блок {@code current} ответа прогноза.
     *
     * @param json тело ответа
     * @return текущая погода
     * @throws WeatherServiceException если ответ не соответствует формату
     */
    public CurrentWeather parseCurrentWeather(String json) throws WeatherServiceException {
        JsonObject current = requireObject(parseObject(json), "current");
        try {
            return new CurrentWeather(
                    LocalDateTime.parse(requireString(current, "time")),
                    requireNumber(current, "temperature_2m").doubleValue(),
                    requireNumber(current, "apparent_temperature").doubleValue(),
                    requireNumber(current, "relative_humidity_2m").intValue(),
                    requireNumber(current, "wind_speed_10m").doubleValue(),
                    WeatherCondition.fromCode(requireNumber(current, "weather_code").intValue()));
        } catch (DateTimeParseException e) {
            throw new WeatherServiceException("Некорректное время в ответе сервиса погоды", e);
        }
    }

    /**
     * Разбирает блок {@code daily} ответа прогноза. Значения в нём хранятся
     * параллельными массивами: i-й элемент каждого массива относится к i-му дню.
     *
     * @param json тело ответа
     * @return прогноз по дням
     * @throws WeatherServiceException если ответ не соответствует формату
     */
    public List<DailyForecast> parseDailyForecast(String json) throws WeatherServiceException {
        JsonObject daily = requireObject(parseObject(json), "daily");
        JsonArray dates = requireArray(daily, "time");
        JsonArray codes = requireArray(daily, "weather_code");
        JsonArray maxTemps = requireArray(daily, "temperature_2m_max");
        JsonArray minTemps = requireArray(daily, "temperature_2m_min");
        JsonArray precipitation = requireArray(daily, "precipitation_probability_max");
        JsonArray wind = requireArray(daily, "wind_speed_10m_max");

        int size = dates.size();
        for (JsonArray array : List.of(codes, maxTemps, minTemps, precipitation, wind)) {
            if (array.size() != size) {
                throw formatError("массивы прогноза имеют разную длину");
            }
        }

        List<DailyForecast> forecast = new ArrayList<>(size);
        try {
            for (int i = 0; i < size; i++) {
                forecast.add(new DailyForecast(
                        LocalDate.parse(dates.get(i).getAsString()),
                        numberOrZero(minTemps.get(i)),
                        numberOrZero(maxTemps.get(i)),
                        (int) numberOrZero(precipitation.get(i)),
                        numberOrZero(wind.get(i)),
                        codes.get(i).isJsonNull()
                                ? WeatherCondition.UNKNOWN
                                : WeatherCondition.fromCode(codes.get(i).getAsInt())));
            }
        } catch (DateTimeParseException | IllegalStateException | NumberFormatException
                 | UnsupportedOperationException e) {
            throw new WeatherServiceException("Некорректные значения в прогнозе погоды", e);
        }
        return forecast;
    }

    private JsonObject parseObject(String json) throws WeatherServiceException {
        try {
            JsonElement element = JsonParser.parseString(json == null ? "" : json);
            if (!element.isJsonObject()) {
                throw formatError("ожидался JSON-объект");
            }
            return element.getAsJsonObject();
        } catch (JsonParseException e) {
            throw new WeatherServiceException("Сервис погоды вернул некорректный JSON", e);
        }
    }

    private JsonObject requireObject(JsonObject parent, String field) throws WeatherServiceException {
        JsonElement value = parent.get(field);
        if (value == null || !value.isJsonObject()) {
            throw formatError("нет объекта " + field);
        }
        return value.getAsJsonObject();
    }

    private JsonArray requireArray(JsonObject parent, String field) throws WeatherServiceException {
        JsonElement value = parent.get(field);
        if (value == null || !value.isJsonArray()) {
            throw formatError("нет массива " + field);
        }
        return value.getAsJsonArray();
    }

    private Number requireNumber(JsonObject parent, String field) throws WeatherServiceException {
        JsonElement value = parent.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw formatError("нет числового поля " + field);
        }
        return value.getAsNumber();
    }

    private String requireString(JsonObject parent, String field) throws WeatherServiceException {
        JsonElement value = parent.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw formatError("нет строкового поля " + field);
        }
        return value.getAsString();
    }

    private String optionalString(JsonObject parent, String field) {
        JsonElement value = parent.get(field);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    private double numberOrZero(JsonElement value) {
        return value == null || value.isJsonNull() ? 0 : value.getAsDouble();
    }

    private WeatherServiceException formatError(String details) {
        return new WeatherServiceException("Неожиданный формат ответа сервиса погоды: " + details);
    }
}
