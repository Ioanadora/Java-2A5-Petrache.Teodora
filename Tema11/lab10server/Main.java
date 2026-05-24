package com.compulsory10.lab10server;

import com.compulsory10.lab10server.ai.CustomAI;
import com.compulsory10.lab10server.ai.Free;
import com.compulsory10.lab10server.ai.GroqAI;
import com.compulsory10.lab10server.ai.RandomAI;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        int port = 1234;
        GameServer server = new GameServer();
        Thread serverThread = Thread.ofVirtual().start(() -> server.start(port));
        Thread.sleep(1000);

        System.out.println("Launching AI players...");
        new Thread(new RandomAI("RandomBot", "localhost", port)).start();
        new Thread(new CustomAI("ExpertBot", "localhost", port)).start();
        new Thread(new Free("SmartBot", "localhost", port)).start();
        new Thread(new GroqAI("GroqBot", "localhost", port, GroqAI.Difficulty.HARD)).start();
        System.out.println("AI players are now playing. ");
        serverThread.join();
    }
}