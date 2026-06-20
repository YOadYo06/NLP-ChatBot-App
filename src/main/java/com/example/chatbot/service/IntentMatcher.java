package com.example.chatbot.service;

import com.example.chatbot.model.Intent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * The "brain" of the chatbot.
 *
 * NLP techniques applied here:
 *  1. Text normalization (lowercasing, punctuation stripping)
 *  2. Tokenization (splitting into words)
 *  3. Stopword removal (filtering noise words that don't carry meaning)
 *  4. Jaccard similarity scoring (set-overlap based similarity between
 *     the user's input and each known training pattern)
 *
 * This is a classic rule-based / bag-of-words NLP approach. It does not
 * require external ML model training, which makes it lightweight,
 * explainable, and easy to extend by simply editing intents.json
 * ("training" the bot on new FAQs without touching code).
 */
@Service
public class IntentMatcher {

    private List<Intent> intents = new ArrayList<>();

    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "the", "is", "are", "was", "were", "i", "you", "do", "does",
            "to", "of", "and", "or", "in", "on", "for", "my", "me", "it", "can",
            "please", "could", "would"
    );

    private static final double MATCH_THRESHOLD = 0.25;

    @PostConstruct
    public void loadIntents() {
        try (InputStream is = getClass().getResourceAsStream("/intents.json")) {
            if (is == null) {
                throw new IllegalStateException("intents.json not found on classpath");
            }
            ObjectMapper mapper = new ObjectMapper();
            intents = mapper.readValue(is, new TypeReference<List<Intent>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to load intents.json", e);
        }
    }

    /**
     * Finds the best-matching intent for the given user input and
     * returns a randomly chosen response from that intent.
     */
    public String getResponse(String userInput) {
        if (userInput == null || userInput.isBlank()) {
            return "Please type something so I can help you.";
        }

        Set<String> userTokens = tokenize(userInput);

        Intent bestIntent = null;
        double bestScore = 0.0;

        for (Intent intent : intents) {
            for (String pattern : intent.getPatterns()) {
                double score = jaccardSimilarity(userTokens, tokenize(pattern));
                if (score > bestScore) {
                    bestScore = score;
                    bestIntent = intent;
                }
            }
        }

        if (bestIntent != null && bestScore >= MATCH_THRESHOLD) {
            List<String> responses = bestIntent.getResponses();
            return responses.get(new Random().nextInt(responses.size()));
        }

        return "I'm not sure I understand. Could you rephrase, or ask about booking, rooms, or payments?";
    }

    private String normalize(String text) {
        return text.toLowerCase().replaceAll("[^a-z0-9\\s]", "").trim();
    }

    private Set<String> tokenize(String text) {
        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> tokens = new HashSet<>(Arrays.asList(normalized.split("\\s+")));
        tokens.removeAll(STOPWORDS);
        return tokens;
    }

    private double jaccardSimilarity(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return (double) intersection.size() / union.size();
    }

    public List<Intent> getIntents() {
        return intents;
    }
}
