package io.github.stevankzt.weatherbot.bot;

import java.util.List;
import java.util.Objects;

/**
 * Ответ бота, не зависящий от конкретного мессенджера.
 *
 * @param text    текст в HTML-разметке
 * @param choices inline-кнопки под сообщением, по одной в строке; может быть пустым
 */
public record BotReply(String text, List<Choice> choices) {

    public BotReply {
        Objects.requireNonNull(text, "text");
        choices = List.copyOf(choices);
    }

    /**
     * Создаёт ответ без кнопок.
     *
     * @param text текст в HTML-разметке
     * @return ответ
     */
    public static BotReply of(String text) {
        return new BotReply(text, List.of());
    }

    /**
     * Inline-кнопка: при нажатии бот получает {@code data}, а не текст сообщения.
     *
     * @param label надпись на кнопке
     * @param data  данные обратного вызова (до 64 байт)
     */
    public record Choice(String label, String data) {

        public Choice {
            Objects.requireNonNull(label, "label");
            Objects.requireNonNull(data, "data");
        }
    }
}
