package com.compulsory10.lab10server.demo;

import com.compulsory10.lab10server.GameServer;
import com.compulsory10.lab10server.ai.RandomAI;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;


public class ConcurrencyDemo {

    private static final int PORT = 8100;
    private static final int CLIENT_COUNT = 3000;

    public static void main(String[] args) throws InterruptedException {
        runDemo(false);
        runDemo(true);
    }

    private static void runDemo(boolean useVirtual) throws InterruptedException {
        String type = useVirtual ? "VIRTUAL THREADS" : "PLATFORM THREADS";
        System.out.println("Starting demo with: " + type);
        
        System.setProperty("useVirtualThreads", String.valueOf(useVirtual));
        GameServer server = new GameServer();
        
        Thread serverThread = new Thread(() -> server.start(PORT));
        serverThread.start();
        

        Thread.sleep(1000);

        long startTime = System.currentTimeMillis();
        AtomicInteger connectedCount = new AtomicInteger(0);

        try (ExecutorService clientExecutor = useVirtual ? 
                Executors.newVirtualThreadPerTaskExecutor() : 
                Executors.newFixedThreadPool(1000)) {

            for (int i = 0; i < CLIENT_COUNT; i++) {
                int id = i;
                clientExecutor.submit(() -> {
                    try {
                        RandomAI ai = new RandomAI("Bot-" + id, "localhost", PORT);
                        ai.run();
                        connectedCount.incrementAndGet();
                    } catch (Exception e) {

                    }
                });
            }
            
            clientExecutor.shutdown();
            clientExecutor.awaitTermination(10, TimeUnit.SECONDS);
        }

        long endTime = System.currentTimeMillis();
        System.out.println("[" + type + "] Finished in " + (endTime - startTime) + "ms");
        System.out.println("[" + type + "] Successful connections (sampled): " + connectedCount.get());

        server.stop();
        serverThread.join(2000);
    }
}
