package io.github.stevankzt.weatherbot.bot;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Кнопки постоянной клавиатуры. Нажатие кнопки присылает боту её надпись,
 * поэтому каждой надписи сопоставлено имя команды.
 */
public final class MainMenu {

    private static final List<List<String>> ROWS = List.of(
            List.of("🌤 Сейчас", "📅 Сегодня"),
            List.of("📆 Завтра", "🗓 Неделя"),
            List.of("🏙 Мой город", "❓ Помощь"));

    private static final Map<String, String> COMMANDS = Map.of(
            "🌤 Сейчас", "now",
            "📅 Сегодня", "today",
            "📆 Завтра", "tomorrow",
            "🗓 Неделя", "week",
            "🏙 Мой город", "city",
            "❓ Помощь", "help");

    private MainMenu() {
    }

    /**
     * Возвращает надписи кнопок по строкам клавиатуры.
     *
     * @return строки кнопок
     */
    public static List<List<String>> rows() {
        return ROWS;
    }

    /**
     * Определяет команду по надписи нажатой кнопки.
     *
     * @param label текст сообщения
     * @return имя команды или пустое значение, если это не кнопка меню
     */
    public static Optional<String> commandFor(String label) {
        return Optional.ofNullable(COMMANDS.get(label.strip()));
    }
}
