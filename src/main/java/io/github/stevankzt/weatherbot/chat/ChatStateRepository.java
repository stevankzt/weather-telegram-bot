package io.github.stevankzt.weatherbot.chat;

import io.github.stevankzt.weatherbot.weather.model.City;

import java.util.List;
import java.util.Optional;

/**
 * Хранит состояние диалога с каждым чатом: выбранный город и последние
 * результаты поиска, из которых пользователь выбирает город кнопкой.
 */
public interface ChatStateRepository {

    /**
     * Возвращает город, выбранный в чате.
     *
     * @param chatId идентификатор чата
     * @return город или пустое значение, если он ещё не выбран
     */
    Optional<City> findCity(long chatId);

    /**
     * Запоминает выбранный город и забывает результаты поиска.
     *
     * @param chatId идентификатор чата
     * @param city   выбранный город
     */
    void saveCity(long chatId, City city);

    /**
     * Запоминает результаты поиска, предложенные пользователю.
     *
     * @param chatId     идентификатор чата
     * @param candidates найденные города
     */
    void saveCandidates(long chatId, List<City> candidates);

    /**
     * Ищет город среди последних результатов поиска.
     *
     * @param chatId идентификатор чата
     * @param cityId идентификатор города
     * @return город или пустое значение, если его нет среди результатов
     */
    Optional<City> findCandidate(long chatId, long cityId);
}
