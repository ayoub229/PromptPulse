package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {
    private final ChatClient chatClient;
    private final ObjectProvider<ToolCallbackProvider> tools;

    public AiAssistantService(ChatModel chatModel, SessionService sessionService,
                              ObjectProvider<ToolCallbackProvider> tools) {
        this.tools = tools;
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("""
                        Tu es l'assistant PromptPulse. Réponds en français à la question de l'utilisateur.
                        Utilise l'historique de la conversation pour répondre aux questions de suivi.
                        Pour les chiffres de consommation, utilise l'outil de données si disponible.
                        Si tu ne peux pas vérifier ces chiffres, indique-le uniquement lorsque la question porte sur eux.
                        """)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    private ChatClient.ChatClientRequestSpec request(String question, String conversationId) {
        var request = chatClient.prompt().user(question)
                .advisors(SessionAdvisors.session(conversationId));
        ToolCallbackProvider provider = tools.getIfAvailable();
        if (provider != null) {
            request.tools(provider);
        }
        return request;
    }

    public String ask(String question, String conversationId) {
        return request(question, conversationId).call().content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return request(question, conversationId).stream().content();
    }
}
