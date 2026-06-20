package com.example.chatbot.model;

import java.util.List;

/**
 * Represents a single intent: a tag, a list of example user phrases
 * (patterns) that map to it, and possible bot responses.
 * Loaded from intents.json - this is effectively the bot's "training data".
 */
public class Intent {

    private String tag;
    private List<String> patterns;
    private List<String> responses;

    public Intent() {
    }

    public Intent(String tag, List<String> patterns, List<String> responses) {
        this.tag = tag;
        this.patterns = patterns;
        this.responses = responses;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public List<String> getPatterns() {
        return patterns;
    }

    public void setPatterns(List<String> patterns) {
        this.patterns = patterns;
    }

    public List<String> getResponses() {
        return responses;
    }

    public void setResponses(List<String> responses) {
        this.responses = responses;
    }
}
