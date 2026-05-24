package com.compulsory10.lab10server.ai;

import java.util.HashMap;
import java.util.Map;


public class CustomAI extends AIClient {
    private final Map<String, String> knowledgeBase = new HashMap<>();

    public CustomAI(String name, String host, int port) {
        super(name, host, port);
        train();
    }

    private void train() {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("question.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    knowledgeBase.put(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (java.io.IOException exception) {
            knowledgeBase.put("Capitala Romaniei?", "Bucuresti");
            knowledgeBase.put("Capitala Frantei?", "Paris");
            knowledgeBase.put("2+2?", "4");
        }
    }

    @Override
    protected String makeMove(String question) {
        for (Map.Entry<String, String> entry : knowledgeBase.entrySet()) {
            if (question.toLowerCase().contains(entry.getKey().toLowerCase()) || 
                entry.getKey().toLowerCase().contains(question.toLowerCase())) {
                return entry.getValue();
            }
        }
        return "I don't know yet";
    }
    public void learn(String question, String correctAnswer) {
        knowledgeBase.put(question, correctAnswer);
    }

    @Override
    protected long getThinkingTime() {
        return 800;
    }
}
