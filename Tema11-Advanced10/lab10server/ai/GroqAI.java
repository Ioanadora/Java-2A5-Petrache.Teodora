package com.compulsory10.lab10server.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

public class GroqAI extends AIClient {
    public enum Difficulty { EASY, MEDIUM, HARD }

    private static final String API_KEY = "cheia pentru groq da git nu ma lasa)))";//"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"; User should replace this
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private final HttpClient httpClient;
    private final Difficulty difficulty;

    public GroqAI(String name, String host, int port, Difficulty difficulty) {
        super(name, host, port);
        this.difficulty = difficulty;
        this.httpClient = HttpClient.newHttpClient();
    }

    @Override
    protected String makeMove(String question) {
        String prompt = generatePrompt(question);
        try {
            return callGroqAPI(prompt);
        } catch (Exception e) {
            System.err.println("Error calling Groq API for " + name + ": " + e.getMessage());
            e.printStackTrace();
            return "Groq is too fast...";
        }
    }

    private String generatePrompt(String question) {
        return switch (difficulty) {
            case EASY -> "Answer this quiz question, but act as if you are not very sure. Sometimes give a wrong answer or be vague. Question: " + question;
            case MEDIUM -> "Answer this quiz question accurately. Be concise. Question: " + question;
            case HARD -> "Answer this quiz question perfectly and very fast. Give only the answer (1-2 words), nothing else. Question: " + question;
        };
    }

    private String callGroqAPI(String prompt) throws Exception {
        if (API_KEY.equals("API_KEY")) {
            return "Please provide a valid key";
        }

        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);

        JsonArray messages = new JsonArray();
        messages.add(message);

        JsonObject body = new JsonObject();
        body.addProperty("model", "llama-3.1-8b-instant");
        body.add("messages", messages);
        body.addProperty("stream", false);
        body.addProperty("temperature", 0);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Groq API returned " + response.statusCode() + ": " + response.body());
        }

        JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();
        return jsonResponse
                .getAsJsonArray("choices").get(0).getAsJsonObject()
                .getAsJsonObject("message")
                .get("content").getAsString().trim();
    }

    @Override
    protected long getThinkingTime() {
        return switch (difficulty) {
            case EASY -> 3000;
            case MEDIUM -> 1500;
            case HARD -> 200;
        };
    }
}
