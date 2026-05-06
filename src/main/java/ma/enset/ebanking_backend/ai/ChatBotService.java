package ma.enset.ebanking_backend.ai;

import lombok.AllArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * @author ELHAID Yousef
 */
@Service
@AllArgsConstructor
public class ChatBotService {

    private final ChatClient chatClient;

    public String chat(String message) {
        return chatClient
                .prompt()
                .system("""
                        You are a helpful banking assistant for E-Banking application.
                        You have access to banking data tools.
                        Always respond in the same language the user writes in.
                        Be concise, professional and helpful.
                        When showing amounts, always include the currency MAD.
                        When listing data, format it clearly.
                        """)
                .user(message)
                .call()
                .content();
    }
}