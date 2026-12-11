package io.github.stevankzt.weatherbot.bot.command;

import io.github.stevankzt.weatherbot.bot.BotReply;

/**
 * Список доступных команд.
 */
public class HelpCommand implements Command {

    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String usage() {
        return "/help";
    }

    @Override
    public String description() {
        return "список команд";
    }

    @Override
    public BotReply execute(long chatId, String argument) {
        return BotReply.of(registry.helpText()
                + "\n\nГород можно не указывать, если он выбран через /city. "
                + "Вместо команд можно пользоваться кнопками внизу.");
    }
}
