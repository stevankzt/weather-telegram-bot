package io.github.stevankzt.weatherbot.bot.command;

import io.github.stevankzt.weatherbot.bot.BotReply;

/**
 * Приветствие при первом запуске бота.
 */
public class StartCommand implements Command {

    private final CommandRegistry registry;

    public StartCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String name() {
        return "start";
    }

    @Override
    public String usage() {
        return "/start";
    }

    @Override
    public String description() {
        return "приветствие";
    }

    @Override
    public BotReply execute(long chatId, String argument) {
        return BotReply.of("Привет! Я показываю погоду в любом городе мира.\n\n"
                + "Для начала выберите город: /city Екатеринбург или просто напишите его название.\n\n"
                + registry.helpText());
    }
}
