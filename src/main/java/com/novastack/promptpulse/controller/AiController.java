package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.AiAskRequest;
import com.novastack.promptpulse.dto.AiAskResponse;
import com.novastack.promptpulse.service.AiAssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiAssistantService assistant;

    public AiController(AiAssistantService assistant) {
        this.assistant = assistant;
    }

    @PostMapping("/ask")
    public AiAskResponse ask(@RequestBody AiAskRequest request) {
        validate(request.question(), request.conversationId());
        return new AiAskResponse(request.conversationId(),
                assistant.ask(request.question(), request.conversationId()));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question, @RequestParam String conversationId) {
        validate(question, conversationId);
        return assistant.stream(question, conversationId);
    }

    private void validate(String question, String conversationId) {
        if (question == null || question.isBlank() || conversationId == null || conversationId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "question et conversationId sont obligatoires");
        }
    }
}
