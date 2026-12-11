package io.github.stevankzt.weatherbot.telegram;

import io.github.stevankzt.weatherbot.bot.BotReply;
import io.github.stevankzt.weatherbot.bot.MainMenu;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

/**
 * Превращает {@link BotReply} в запрос отправки сообщения Telegram.
 * Если в ответе есть варианты выбора, под сообщением показываются inline-кнопки,
 * иначе — постоянная клавиатура главного меню.
 */
public class TelegramReplyMapper {

    private final ReplyKeyboardMarkup mainMenu = createMainMenu();

    /**
     * Создаёт запрос отправки сообщения.
     *
     * @param chatId идентификатор чата
     * @param reply  ответ бота
     * @return запрос для Telegram Bot API
     */
    public SendMessage toSendMessage(long chatId, BotReply reply) {
        ReplyKeyboard keyboard = reply.choices().isEmpty() ? mainMenu : toInlineKeyboard(reply.choices());
        return SendMessage.builder()
                .chatId(chatId)
                .text(reply.text())
                .parseMode(ParseMode.HTML)
                .replyMarkup(keyboard)
                .build();
    }

    private InlineKeyboardMarkup toInlineKeyboard(List<BotReply.Choice> choices) {
        List<InlineKeyboardRow> rows = choices.stream()
                .map(choice -> new InlineKeyboardRow(InlineKeyboardButton.builder()
                        .text(choice.label())
                        .callbackData(choice.data())
                        .build()))
                .toList();
        return new InlineKeyboardMarkup(rows);
    }

    private static ReplyKeyboardMarkup createMainMenu() {
        List<KeyboardRow> rows = MainMenu.rows().stream()
                .map(labels -> new KeyboardRow(labels.toArray(String[]::new)))
                .toList();
        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup(rows);
        markup.setResizeKeyboard(true);
        markup.setIsPersistent(true);
        return markup;
    }
}
