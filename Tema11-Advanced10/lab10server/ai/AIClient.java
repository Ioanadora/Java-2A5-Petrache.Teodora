package com.compulsory10.lab10server.ai;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public abstract class AIClient implements Runnable {
    protected String name;
    protected String host;
    protected int port;
    protected Socket socket;
    protected PrintWriter out;
    protected BufferedReader in;
    protected boolean running = true;

    public AIClient(String name, String host, int port) {
        this.name = name;
        this.host = host;
        this.port = port;
    }

    @Override
    public void run() {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println(name + " connected to server.");
            out.println("join " + name);
            String response;
            while (running && (response = in.readLine()) != null) {
                handleServerResponse(response);
            }
        } catch (IOException exception) {
            if (running) {
                System.err.println(name + " disconnected: " + exception.getMessage());
            }
        } finally {
            close();
        }
    }

    protected String currentQuestion;
    protected void handleServerResponse(String response) {
        if (response.startsWith("QUESTION:") || response.startsWith("NEXT QUESTION:")) {
            currentQuestion = response.substring(response.indexOf(":") + 1).trim();
            System.out.println(name + " received question: " + currentQuestion);
        } else if (response.startsWith("PLAYER_ANSWERED:")) {
            String parts = response.substring(response.indexOf(":") + 1).trim();
            String[] tokens = parts.split("\\|", 2);
            String otherPlayerName = tokens[0].trim();
            
            if (!otherPlayerName.equalsIgnoreCase(name) && !otherPlayerName.toLowerCase().contains("bot")) {
                if (currentQuestion != null) {
                    String answer = makeMove(currentQuestion);
                    if (answer != null) {
                        try { Thread.sleep(getThinkingTime()); } catch (InterruptedException ignored) {}
                        out.println("answer " + answer);
                        currentQuestion = null;
                    }
                }
            }
        } else if (response.contains("Quiz finished!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!11")) {
            System.out.println(name + " finished the quiz.");
            out.println("exit");
            running = false;
        }
    }

    protected abstract String makeMove(String question);
    
    protected long getThinkingTime() {
        return 1000;
    }

    public void stop() {
        running = false;
        close();
    }

    private void close() {
        try {
            if (socket != null) socket.close();
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
