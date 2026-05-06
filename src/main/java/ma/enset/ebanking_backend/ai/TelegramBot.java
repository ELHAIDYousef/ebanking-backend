package ma.enset.ebanking_backend.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * @author ELHAID Yousef
 */
@Component
@Slf4j
public class TelegramBot extends TelegramLongPollingBot {

    private final ChatBotService chatBotService;
    private final String botUsername;

    public TelegramBot(
            ChatBotService chatBotService,
            @Value("${telegram.bot.token}") String botToken,
            @Value("${telegram.bot.username}") String botUsername) {
        super(botToken);
        this.chatBotService = chatBotService;
        this.botUsername = botUsername;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String chatId = update.getMessage().getChatId().toString();
            String userMessage = update.getMessage().getText();
            String firstName = update.getMessage().getFrom().getFirstName();

            log.info("Received message from {}: {}", firstName, userMessage);

            if (userMessage.equals("/start")) {
                sendMessage(chatId,
                        "Hello " + firstName + "! I'm your E-Banking assistant.\n\n" +
                                "You can ask me things like:\n" +
                                "• List all customers\n" +
                                "• Show accounts for customer X\n" +
                                "• What is the total balance?"
                );
                return;
            }

            sendMessage(chatId, "Processing your request...");

            try {
                String response = chatBotService.chat(userMessage);
                log.info("AI response: {}", response);
                sendMessage(chatId, response);
            } catch (Exception e) {
                log.error("Error processing message: {}", e.getMessage(), e);
                sendMessage(chatId, "Error: " + e.getMessage());
            }
        }
    }
    @Override
    public void onRegister() {
        log.info("Telegram bot registered: {}", getBotUsername());
    }


    private void sendMessage(String chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Error sending Telegram message: {}", e.getMessage());
        }
    }
}