package io.github.stevankzt.weatherbot.bot;

import io.github.stevankzt.weatherbot.chat.InMemoryChatStateRepository;
import io.github.stevankzt.weatherbot.weather.WeatherService;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;
import io.github.stevankzt.weatherbot.weather.model.CurrentWeather;
import io.github.stevankzt.weatherbot.weather.model.DailyForecast;
import io.github.stevankzt.weatherbot.weather.model.WeatherCondition;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandDispatcherTest {

    private static final long CHAT = 42;
    private static final City EKB = new City(1, "Екатеринбург", "Свердловская Область", "Россия",
            56.85, 60.61, "Asia/Yekaterinburg");
    private static final City MOSCOW = new City(2, "Москва", "Москва", "Россия", 55.75, 37.61, "Europe/Moscow");

    private final FakeWeatherService service = new FakeWeatherService();
    private final CommandDispatcher dispatcher =
            WeatherBotFactory.createDispatcher(service, new InMemoryChatStateRepository());

    @Test
    void startShowsGreetingAndCommands() {
        String text = dispatcher.handleText(CHAT, "/start").text();

        assertTrue(text.contains("Привет"));
        assertTrue(text.contains("/week"));
    }

    @Test
    void unknownCommandSuggestsHelp() {
        assertTrue(dispatcher.handleText(CHAT, "/foo").text().contains("/help"));
    }

    @Test
    void forecastWithoutCityAsksToChooseOne() {
        assertTrue(dispatcher.handleText(CHAT, "/now").text().contains("/city"));
    }

    @Test
    void singleSearchResultIsSelectedImmediately() {
        service.cities = List.of(EKB);

        dispatcher.handleText(CHAT, "/city Екатеринбург");
        String text = dispatcher.handleText(CHAT, "/now").text();

        assertTrue(text.contains("Екатеринбург"));
        assertTrue(text.contains("-10°C"));
    }

    @Test
    void plainTextIsTreatedAsCitySearch() {
        service.cities = List.of(EKB);

        assertTrue(dispatcher.handleText(CHAT, "Екатеринбург").text().startsWith("Город выбран"));
    }

    @Test
    void severalResultsAreOfferedAsButtons() {
        service.cities = List.of(EKB, MOSCOW);

        BotReply reply = dispatcher.handleText(CHAT, "/city Ека");
        assertEquals(2, reply.choices().size());

        String data = reply.choices().get(1).data();
        assertTrue(dispatcher.handleCallback(CHAT, data).text().contains("Москва"));
        assertTrue(dispatcher.handleText(CHAT, "🏙 Мой город").text().contains("Москва"));
    }

    @Test
    void outdatedChoiceIsRejected() {
        assertTrue(dispatcher.handleCallback(CHAT, "city:999").text().contains("устарел"));
        assertTrue(dispatcher.handleCallback(CHAT, "city:abc").text().contains("Не удалось"));
    }

    @Test
    void commandAcceptsBotMentionAndCityArgument() {
        service.cities = List.of(EKB);

        assertTrue(dispatcher.handleText(CHAT, "/tomorrow@weather_bot Екатеринбург").text().contains("Завтра"));
        assertTrue(dispatcher.handleText(CHAT, "/week Екатеринбург").text().contains("7 дн."));
    }

    @Test
    void invalidQueryIsRejectedWithoutApiCall() {
        assertTrue(dispatcher.handleText(CHAT, "/city 1").text().contains("короткое"));
        assertTrue(dispatcher.handleText(CHAT, "/city 12345").text().contains("буквы"));
        assertEquals(0, service.calls);
    }

    @Test
    void serviceErrorBecomesFriendlyMessage() {
        service.cities = List.of(EKB);
        dispatcher.handleText(CHAT, "/city Екатеринбург");
        service.failure = new WeatherServiceException("Сервис погоды не ответил вовремя");

        String text = dispatcher.handleText(CHAT, "/today").text();

        assertTrue(text.contains("не ответил вовремя"));
    }

    /** Подставной сервис погоды, который не ходит в сеть. */
    private static final class FakeWeatherService implements WeatherService {

        private List<City> cities = List.of();
        private WeatherServiceException failure;
        private int calls;

        @Override
        public List<City> findCities(String query, int limit) throws WeatherServiceException {
            calls++;
            throwIfFailing();
            return cities.subList(0, Math.min(limit, cities.size()));
        }

        @Override
        public CurrentWeather getCurrentWeather(City city) throws WeatherServiceException {
            calls++;
            throwIfFailing();
            return new CurrentWeather(LocalDateTime.of(2026, 12, 11, 15, 45), -10.3, -15.2, 89, 2.9,
                    WeatherCondition.SNOW);
        }

        @Override
        public List<DailyForecast> getDailyForecast(City city, int days) throws WeatherServiceException {
            calls++;
            throwIfFailing();
            List<DailyForecast> result = new ArrayList<>();
            for (int i = 0; i < days; i++) {
                result.add(new DailyForecast(LocalDate.of(2026, 12, 11).plusDays(i), -16, -10, 20, 4,
                        WeatherCondition.OVERCAST));
            }
            return result;
        }

        private void throwIfFailing() throws WeatherServiceException {
            if (failure != null) {
                throw failure;
            }
        }
    }
}
