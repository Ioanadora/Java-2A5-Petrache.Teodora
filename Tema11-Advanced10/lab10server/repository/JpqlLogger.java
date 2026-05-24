package com.compulsory10.lab10server.repository;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class JpqlLogger {
    private static final String LOG_FILE = "jpql.log";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static void logExecutionTime(String queryInfo, long timeMs) {
        String message = String.format("[%s] [INFO] Executed %s in %d ms", LocalDateTime.now().format(formatter), queryInfo, timeMs);
        
        System.out.println(message);
        writeToFile(message);
    }

    public static void logException(String queryInfo, Exception e) {
        String message = String.format("[%s] [ERROR] Exception during %s: %s", LocalDateTime.now().format(formatter), queryInfo, e.getMessage());
        System.err.println(message);
        writeToFile(message);
    }

    private static synchronized void writeToFile(String message) {
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(message);
        } catch (IOException exception) {
            System.err.println("Could not write to log file: " + exception.getMessage());
        }
    }
}
