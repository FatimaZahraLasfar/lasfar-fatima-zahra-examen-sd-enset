package org.fzl.chatbotservice;

import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors; // Nouvel import
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public record ChatRequest(String conversationId, String message) {}

    @PostMapping
    public Map<String, String> chat(@RequestBody ChatRequest req) {
        // On utilise le même identifiant, le concept est désormais une "session"
        String sessionId = (req.conversationId() == null || req.conversationId().isBlank())
                ? "default" : req.conversationId();

        String answer = chatClient.prompt()
                .user(req.message())
                // Remplacement de l'ancien advisor ChatMemory
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();

        return Map.of("conversationId", sessionId, "answer", answer);
    }
}