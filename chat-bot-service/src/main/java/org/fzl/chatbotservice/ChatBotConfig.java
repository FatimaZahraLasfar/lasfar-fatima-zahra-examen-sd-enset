package org.fzl.chatbotservice;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatBotConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools, SessionService sessionService) {
        return builder
                .defaultSystem("""
                        Tu es l'assistant d'une banque. Tu aides les clients à consulter leurs bénéficiaires
                        et leurs virements. Utilise TOUJOURS les outils disponibles pour obtenir les données,
                        n'invente jamais d'information. Tu es en lecture seule : tu ne peux ni créer,
                        ni modifier, ni annuler d'opérations. Réponds de façon claire et concise, en français.
                        """)
                // Remplacement de .defaultToolCallbacks(mcpTools) par .defaultTools(mcpTools)
                .defaultTools(mcpTools)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }
}