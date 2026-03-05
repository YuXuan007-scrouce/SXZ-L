package yuxuan.webspringai.service;

import reactor.core.publisher.Flux;

public interface AIChatService {
    Flux<String> chatWithMemoryAndRag(String message, String conversationId);
}
