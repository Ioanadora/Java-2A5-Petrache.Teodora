package com.compulsory10.lab10server.ai;

import java.util.Random;

public class RandomAI extends AIClient {
    private final Random random = new Random();
    private final String[] possibleAnswers = {"Bucuresti", "Paris", "4", "Albastru", "Roma", "Londra", "Berlin", "Madrid", "Washington", "Tokyo", "42", "Portocaliu"};

    public RandomAI(String name, String host, int port) {
        super(name, host, port);
    }

    @Override
    protected String makeMove(String question) {
        return possibleAnswers[random.nextInt(possibleAnswers.length)];
    }

    @Override
    protected long getThinkingTime() {
        return 500 + random.nextInt(1500); // Random thinking time between 0.5s and 2s
    }
}
