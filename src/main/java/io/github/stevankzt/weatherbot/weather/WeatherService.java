package io.github.stevankzt.weatherbot.weather;

import io.github.stevankzt.weatherbot.weather.model.City;
import io.github.stevankzt.weatherbot.weather.model.CurrentWeather;
import io.github.stevankzt.weatherbot.weather.model.DailyForecast;

import java.util.List;

/**
 * Источник данных о погоде. Бот работает только с этим интерфейсом и не зависит
 * от конкретного API.
 */
public interface WeatherService {

    /** Наибольшее число дней, на которое можно запросить прогноз. */
    int MAX_FORECAST_DAYS = 16;

    /**
     * Ищет населённые пункты по названию.
     *
     * @param query часть названия
     * @param limit наибольшее число результатов
     * @return найденные места, пустой список, если ничего не найдено
     * @throws WeatherServiceException если сервис недоступен или вернул некорректный ответ
     */
    List<City> findCities(String query, int limit) throws WeatherServiceException;

    /**
     * Получает текущую погоду.
     *
     * @param city населённый пункт
     * @return текущая погода
     * @throws WeatherServiceException если сервис недоступен или вернул некорректный ответ
     */
    CurrentWeather getCurrentWeather(City city) throws WeatherServiceException;

    /**
     * Получает прогноз по дням, начиная с сегодняшнего.
     *
     * @param city населённый пункт
     * @param days число дней, от 1 до {@link #MAX_FORECAST_DAYS}
     * @return прогноз, по одному элементу на день
     * @throws WeatherServiceException если сервис недоступен или вернул некорректный ответ
     */
    List<DailyForecast> getDailyForecast(City city, int days) throws WeatherServiceException;
}
