package com.example.chatbot.service;

import com.example.chatbot.model.ChatMessage;
import com.example.chatbot.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final IntentMatcher intentMatcher;
    private final ChatMessageRepository chatMessageRepository;

    @Autowired
    public ChatService(IntentMatcher intentMatcher, ChatMessageRepository chatMessageRepository) {
        this.intentMatcher = intentMatcher;
        this.chatMessageRepository = chatMessageRepository;
    }

    public String processMessage(String sessionId, String userMessage) {
        chatMessageRepository.save(
                new ChatMessage(sessionId, "user", userMessage, LocalDateTime.now())
        );

        String reply = intentMatcher.getResponse(userMessage);

        chatMessageRepository.save(
                new ChatMessage(sessionId, "bot", reply, LocalDateTime.now())
        );

        return reply;
    }

    public List<ChatMessage> getHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByTimestampAsc(sessionId);
    }
}
