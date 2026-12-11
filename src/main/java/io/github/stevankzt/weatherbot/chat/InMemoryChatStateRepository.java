package io.github.stevankzt.weatherbot.chat;

import io.github.stevankzt.weatherbot.weather.model.City;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Хранилище состояния чатов в памяти. Данные теряются при перезапуске бота.
 * Безопасно для использования из нескольких потоков.
 */
public class InMemoryChatStateRepository implements ChatStateRepository {

    private final Map<Long, City> cities = new ConcurrentHashMap<>();
    private final Map<Long, List<City>> candidates = new ConcurrentHashMap<>();

    @Override
    public Optional<City> findCity(long chatId) {
        return Optional.ofNullable(cities.get(chatId));
    }

    @Override
    public void saveCity(long chatId, City city) {
        cities.put(chatId, city);
        candidates.remove(chatId);
    }

    @Override
    public void saveCandidates(long chatId, List<City> found) {
        candidates.put(chatId, List.copyOf(found));
    }

    @Override
    public Optional<City> findCandidate(long chatId, long cityId) {
        return candidates.getOrDefault(chatId, List.of()).stream()
                .filter(city -> city.id() == cityId)
                .findFirst();
    }
}
