package io.github.stevankzt.weatherbot.bot;

import io.github.stevankzt.weatherbot.bot.command.CityCommand;
import io.github.stevankzt.weatherbot.bot.command.CommandRegistry;
import io.github.stevankzt.weatherbot.bot.command.DayForecastCommand;
import io.github.stevankzt.weatherbot.bot.command.HelpCommand;
import io.github.stevankzt.weatherbot.bot.command.NowCommand;
import io.github.stevankzt.weatherbot.bot.command.StartCommand;
import io.github.stevankzt.weatherbot.bot.command.WeekCommand;
import io.github.stevankzt.weatherbot.bot.format.WeatherFormatter;
import io.github.stevankzt.weatherbot.chat.ChatStateRepository;
import io.github.stevankzt.weatherbot.weather.WeatherService;

/**
 * Собирает диспетчер со всеми командами бота.
 */
public final class WeatherBotFactory {

    private WeatherBotFactory() {
    }

    /**
     * Создаёт диспетчер команд.
     *
     * @param weatherService источник погоды
     * @param repository     хранилище состояния чатов
     * @return готовый диспетчер
     */
    public static CommandDispatcher createDispatcher(WeatherService weatherService, ChatStateRepository repository) {
        WeatherFormatter formatter = new WeatherFormatter();
        CommandRegistry registry = new CommandRegistry();
        CityCommand cityCommand = new CityCommand(weatherService, repository);

        registry.register(new StartCommand(registry));
        registry.register(cityCommand);
        registry.register(new NowCommand(weatherService, repository, formatter));
        registry.register(DayForecastCommand.today(weatherService, repository, formatter));
        registry.register(DayForecastCommand.tomorrow(weatherService, repository, formatter));
        registry.register(new WeekCommand(weatherService, repository, formatter));
        registry.register(new HelpCommand(registry));

        return new CommandDispatcher(registry, cityCommand);
    }
}
