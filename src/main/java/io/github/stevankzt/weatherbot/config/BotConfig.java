package io.github.stevankzt.weatherbot.config;

import java.util.Map;

/**
 * Настройки запуска бота. Токен читается из переменной окружения и никогда
 * не хранится в исходном коде.
 *
 * @param token токен бота, выданный @BotFather
 */
public record BotConfig(String token) {

    /** Имя переменной окружения с токеном бота. */
    public static final String TOKEN_VARIABLE = "TELEGRAM_BOT_TOKEN";

    /**
     * Читает настройки из переменных окружения.
     *
     * @param environment переменные окружения, обычно {@link System#getenv()}
     * @return настройки
     * @throws IllegalStateException если токен не задан или имеет неверный формат
     */
    public static BotConfig fromEnvironment(Map<String, String> environment) {
        String token = environment.get(TOKEN_VARIABLE);
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Не задана переменная окружения " + TOKEN_VARIABLE);
        }
        token = token.strip();
        if (!token.matches("\\d+:[\\w-]+")) {
            throw new IllegalStateException("Значение " + TOKEN_VARIABLE
                    + " не похоже на токен бота (ожидается формат 123456:ABC...)");
        }
        return new BotConfig(token);
    }

    @Override
    public String toString() {
        return "BotConfig[token=***]";
    }
}
