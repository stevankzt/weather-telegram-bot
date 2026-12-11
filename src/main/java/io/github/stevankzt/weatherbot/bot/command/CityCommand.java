package io.github.stevankzt.weatherbot.bot.command;

import io.github.stevankzt.weatherbot.bot.BotReply;
import io.github.stevankzt.weatherbot.bot.format.WeatherFormatter;
import io.github.stevankzt.weatherbot.chat.ChatStateRepository;
import io.github.stevankzt.weatherbot.weather.WeatherService;
import io.github.stevankzt.weatherbot.weather.WeatherServiceException;
import io.github.stevankzt.weatherbot.weather.model.City;

import java.util.List;
import java.util.Optional;

/**
 * Поиск и выбор города. Если найдено несколько городов, пользователь выбирает
 * нужный inline-кнопкой; без аргумента команда показывает текущий город.
 */
public class CityCommand implements Command {

    /** Префикс данных inline-кнопки выбора города. */
    public static final String CALLBACK_PREFIX = "city:";

    static final int MAX_RESULTS = 5;
    static final int MIN_QUERY_LENGTH = 2;
    static final int MAX_QUERY_LENGTH = 100;

    private final WeatherService weatherService;
    private final ChatStateRepository repository;

    public CityCommand(WeatherService weatherService, ChatStateRepository repository) {
        this.weatherService = weatherService;
        this.repository = repository;
    }

    @Override
    public String name() {
        return "city";
    }

    @Override
    public String usage() {
        return "/city <название>";
    }

    @Override
    public String description() {
        return "найти и выбрать город";
    }

    @Override
    public BotReply execute(long chatId, String argument) throws WeatherServiceException {
        if (argument.isEmpty()) {
            return BotReply.of(repository.findCity(chatId)
                    .map(city -> "Ваш город: <b>" + WeatherFormatter.escape(city.displayName()) + "</b>\n"
                            + "Чтобы сменить его, отправьте /city и название.")
                    .orElse("Город пока не выбран. Отправьте /city и название, например: /city Москва"));
        }
        Optional<String> error = validateQuery(argument);
        if (error.isPresent()) {
            return BotReply.of(error.get());
        }

        List<City> found = weatherService.findCities(argument, MAX_RESULTS);
        if (found.isEmpty()) {
            return BotReply.of("Город «" + WeatherFormatter.escape(argument) + "» не найден. "
                    + "Проверьте название или попробуйте написать его иначе.");
        }
        if (found.size() == 1) {
            return select(chatId, found.get(0));
        }
        repository.saveCandidates(chatId, found);
        List<BotReply.Choice> choices = found.stream()
                .map(city -> new BotReply.Choice(city.displayName(), CALLBACK_PREFIX + city.id()))
                .toList();
        return new BotReply("Найдено несколько городов, выберите нужный:", choices);
    }

    /**
     * Обрабатывает нажатие inline-кнопки с городом.
     *
     * @param chatId идентификатор чата
     * @param data   данные кнопки, начинаются с {@link #CALLBACK_PREFIX}
     * @return ответ пользователю
     */
    public BotReply onChoice(long chatId, String data) {
        long cityId;
        try {
            cityId = Long.parseLong(data.substring(CALLBACK_PREFIX.length()));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return BotReply.of("Не удалось распознать выбор. Повторите поиск: /city название");
        }
        return repository.findCandidate(chatId, cityId)
                .map(city -> select(chatId, city))
                .orElse(BotReply.of("Этот список уже устарел. Повторите поиск: /city название"));
    }

    /**
     * Проверяет поисковый запрос.
     *
     * @param query запрос
     * @return сообщение об ошибке или пустое значение, если запрос корректен
     */
    static Optional<String> validateQuery(String query) {
        if (query.length() < MIN_QUERY_LENGTH) {
            return Optional.of("Название слишком короткое: нужно хотя бы " + MIN_QUERY_LENGTH + " символа.");
        }
        if (query.length() > MAX_QUERY_LENGTH) {
            return Optional.of("Название слишком длинное: не больше " + MAX_QUERY_LENGTH + " символов.");
        }
        if (query.chars().noneMatch(Character::isLetter)) {
            return Optional.of("Название города должно содержать буквы.");
        }
        return Optional.empty();
    }

    private BotReply select(long chatId, City city) {
        repository.saveCity(chatId, city);
        return BotReply.of("Город выбран: <b>" + WeatherFormatter.escape(city.displayName()) + "</b>\n"
                + "Теперь можно узнать погоду: /now, /today, /tomorrow, /week");
    }
}
