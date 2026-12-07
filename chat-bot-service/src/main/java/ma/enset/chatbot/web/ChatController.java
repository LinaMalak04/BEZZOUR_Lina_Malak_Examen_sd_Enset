package ma.enset.chatbot.web;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Assistant conversationnel : le LLM (OpenAI) utilise les outils MCP
 * exposes par beneficiary-service et transfer-service (lecture seule).
 */
@RestController
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant d'une banque. Tu reponds en francais, de facon courte.
                        Utilise les outils disponibles pour consulter les beneficiaires et les virements.
                        Les montants sont en dirhams marocains (DH).
                        Tu ne peux que consulter les donnees, jamais les modifier.
                        Si l'information n'est pas disponible, dis-le.
                        """)
                .defaultToolCallbacks(mcpTools)
                .build();
    }

    // Exemple : GET http://localhost:8083/chat?query=Quels sont les beneficiaires ?
    @GetMapping(value = "/chat", produces = "text/plain;charset=UTF-8")
    public String chat(@RequestParam String query) {
        return chatClient.prompt().user(query).call().content();
    }
}
