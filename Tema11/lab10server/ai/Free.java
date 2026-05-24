package com.compulsory10.lab10server.ai;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
public class Free extends AIClient {
    private final HttpClient httpClient;

    public Free(String name, String host, int port) {
        super(name, host, port);
        this.httpClient = HttpClient.newHttpClient();
    }

    @Override
    protected String makeMove(String question) {
        try {
            return callFreeAPI(question);
        } catch (Exception exception) {
            System.err.println("Error calling Free API for " + name + ": " + exception.getMessage());
            return "My brain is disconnected right now...";
        }
    }

    private String callFreeAPI(String question) throws Exception {
        String prompt = "Answer this quiz question concisely (1-2 words): " + question;
        String encodedPrompt = URLEncoder.encode(prompt, StandardCharsets.UTF_8);
        String url = "https://text.pollinations.ai/" + encodedPrompt;
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
                
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("API returned status " + response.statusCode());
        }
        return response.body().trim().replaceAll("\\s+", " ");
    }

    @Override
    protected long getThinkingTime() {
        return 500;
    }
}
