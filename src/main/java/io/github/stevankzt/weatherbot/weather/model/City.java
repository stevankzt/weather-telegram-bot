package io.github.stevankzt.weatherbot.weather.model;

import java.util.Objects;

/**
 * Населённый пункт, найденный геокодером.
 *
 * @param id        идентификатор места в базе геокодера
 * @param name      название
 * @param region    регион (область, штат), может быть пустым
 * @param country   страна, может быть пустой
 * @param latitude  широта в градусах
 * @param longitude долгота в градусах
 * @param timezone  часовой пояс в формате IANA, например {@code Asia/Yekaterinburg}
 */
public record City(long id, String name, String region, String country,
                   double latitude, double longitude, String timezone) {

    public City {
        Objects.requireNonNull(name, "name");
        region = region == null ? "" : region;
        country = country == null ? "" : country;
        timezone = timezone == null || timezone.isBlank() ? "auto" : timezone;
    }

    /**
     * Возвращает подробное название: город, регион и страна через запятую.
     *
     * @return название для показа пользователю
     */
    public String displayName() {
        StringBuilder result = new StringBuilder(name);
        if (!region.isBlank() && !region.equals(name)) {
            result.append(", ").append(region);
        }
        if (!country.isBlank()) {
            result.append(", ").append(country);
        }
        return result.toString();
    }
}
