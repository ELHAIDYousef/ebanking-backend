package ma.enset.ebanking_backend.ai;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author ELHAID Yousef
 */
@RestController
@RequestMapping("/api/chat")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatBotService chatBotService;

    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String response = chatBotService.chat(message);
        return Map.of("response", response);
    }
}