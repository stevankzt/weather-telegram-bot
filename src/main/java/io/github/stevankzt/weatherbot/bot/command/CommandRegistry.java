package io.github.stevankzt.weatherbot.bot.command;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Набор команд бота с поиском по имени. Порядок регистрации сохраняется
 * и используется в справке.
 */
public class CommandRegistry {

    private final Map<String, Command> commands = new LinkedHashMap<>();

    /**
     * Добавляет команду.
     *
     * @param command команда
     * @throws IllegalArgumentException если команда с таким именем уже есть
     */
    public void register(Command command) {
        String key = command.name().toLowerCase(Locale.ROOT);
        if (commands.putIfAbsent(key, command) != null) {
            throw new IllegalArgumentException("Команда уже зарегистрирована: " + key);
        }
    }

    /**
     * Ищет команду по имени без учёта регистра.
     *
     * @param name имя без косой черты
     * @return команда или пустое значение
     */
    public Optional<Command> find(String name) {
        return Optional.ofNullable(commands.get(name.toLowerCase(Locale.ROOT)));
    }

    /**
     * Возвращает все команды в порядке регистрации.
     *
     * @return неизменяемая коллекция команд
     */
    public Collection<Command> all() {
        return Collections.unmodifiableCollection(commands.values());
    }

    /**
     * Формирует список команд для справки.
     *
     * @return текст в HTML-разметке
     */
    public String helpText() {
        StringBuilder text = new StringBuilder("<b>Команды</b>\n");
        for (Command command : commands.values()) {
            text.append('\n').append(command.usage()
                            .replace("<", "&lt;").replace(">", "&gt;"))
                    .append(" — ").append(command.description());
        }
        return text.toString();
    }
}
