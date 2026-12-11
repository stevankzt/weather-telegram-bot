package io.github.stevankzt.weatherbot.weather;

/**
 * Ошибка при обращении к сервису погоды: нет сети, сервер ответил ошибкой
 * или прислал данные в неожиданном формате.
 */
public class WeatherServiceException extends Exception {

    public WeatherServiceException(String message) {
        super(message);
    }

    public WeatherServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
