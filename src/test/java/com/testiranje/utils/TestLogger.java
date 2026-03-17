package com.testiranje.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestLogger {
    private static final String REPORT_FILE = "test-report.txt";
    private static PrintWriter writer;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void initialize() {
        try {
            writer = new PrintWriter(new FileWriter(REPORT_FILE, false));
            writer.println("================================================================================");
            writer.println("                    ACOUSTIC UNION WEB SHOP - TEST REPORT");
            writer.println("================================================================================");
            writer.println("Test Execution Date: " + LocalDateTime.now().format(formatter));
            writer.println("================================================================================\n");
            writer.flush();
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    public static void logTestStart(String testName, String testDescription) {
        String message = String.format("[%s] TEST STARTED: %s\nDescription: %s\n",
                LocalDateTime.now().format(formatter), testName, testDescription);
        System.out.println(message);
        if (writer != null) {
            writer.println(message);
            writer.flush();
        }
    }

    public static void logTestResult(String testName, String testDescription, boolean passed) {
        String status = passed ? "PASSED ✓" : "FAILED ✗";
        String message = String.format("[%s] TEST %s: %s\nDescription: %s\nResult: %s\n%s\n",
                LocalDateTime.now().format(formatter), status, testName, testDescription,
                passed ? "Test executed successfully" : "Test failed",
                "--------------------------------------------------------------------------------");
        System.out.println(message);
        if (writer != null) {
            writer.println(message);
            writer.flush();
        }
    }

    public static void logInfo(String message) {
        String logMessage = String.format("[%s] INFO: %s", LocalDateTime.now().format(formatter), message);
        System.out.println(logMessage);
        if (writer != null) {
            writer.println(logMessage);
            writer.flush();
        }
    }

    public static void logError(String message) {
        String logMessage = String.format("[%s] ERROR: %s", LocalDateTime.now().format(formatter), message);
        System.err.println(logMessage);
        if (writer != null) {
            writer.println(logMessage);
            writer.flush();
        }
    }

    public static void logCompanyInfo(String companyInfo) {
        if (writer != null) {
            writer.println("\n================================================================================");
            writer.println("                         COMPANY INFORMATION");
            writer.println("================================================================================");
            writer.println(companyInfo);
            writer.println("================================================================================\n");
            writer.flush();
        }
    }

    public static void logPerformanceResults(String results) {
        if (writer != null) {
            writer.println("\n================================================================================");
            writer.println("                       PERFORMANCE TEST RESULTS");
            writer.println("================================================================================");
            writer.println(results);
            writer.println("================================================================================\n");
            writer.flush();
        }
    }

    public static void closeReport() {
        if (writer != null) {
            writer.println("\n================================================================================");
            writer.println("                           TEST EXECUTION COMPLETED");
            writer.println("================================================================================");
            writer.println("Report generated at: " + LocalDateTime.now().format(formatter));
            writer.println("================================================================================");
            writer.close();
        }
    }
}
