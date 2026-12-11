package io.github.stevankzt.weatherbot;

import io.github.stevankzt.weatherbot.bot.CommandDispatcher;
import io.github.stevankzt.weatherbot.bot.WeatherBotFactory;
import io.github.stevankzt.weatherbot.chat.InMemoryChatStateRepository;
import io.github.stevankzt.weatherbot.config.BotConfig;
import io.github.stevankzt.weatherbot.telegram.TelegramReplyMapper;
import io.github.stevankzt.weatherbot.telegram.WeatherTelegramBot;
import io.github.stevankzt.weatherbot.weather.openmeteo.OpenMeteoWeatherService;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.concurrent.CountDownLatch;

/**
 * Точка входа: читает настройки, собирает зависимости и запускает бота.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        BotConfig config;
        try {
            config = BotConfig.fromEnvironment(System.getenv());
        } catch (IllegalStateException e) {
            System.err.println(e.getMessage());
            System.err.println("Получите токен у @BotFather и задайте его, например:");
            System.err.println("  $env:" + BotConfig.TOKEN_VARIABLE + " = \"123456:ABC...\"   (PowerShell)");
            System.err.println("  export " + BotConfig.TOKEN_VARIABLE + "=123456:ABC...      (bash)");
            System.exit(1);
            return;
        }

        CommandDispatcher dispatcher = WeatherBotFactory.createDispatcher(
                new OpenMeteoWeatherService(), new InMemoryChatStateRepository());
        WeatherTelegramBot bot = new WeatherTelegramBot(
                new OkHttpTelegramClient(config.token()), dispatcher, new TelegramReplyMapper());

        CountDownLatch stopped = new CountDownLatch(1);
        try (TelegramBotsLongPollingApplication application = new TelegramBotsLongPollingApplication()) {
            application.registerBot(config.token(), bot);
            Runtime.getRuntime().addShutdownHook(new Thread(stopped::countDown));
            System.out.println("Бот запущен. Нажмите Ctrl+C для остановки.");
            stopped.await();
        } catch (TelegramApiException e) {
            System.err.println("Не удалось подключиться к Telegram: " + e.getMessage());
            System.exit(1);
        }
    }
}
