 

package com.smartlog;

import java.util.HashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class LogAnalyzer {

    private RuleManager ruleManager;

    private Map<String, Integer> errorCount = new HashMap<>();
    private Map<String, Integer> patternCount = new HashMap<>();

    // VS Code-la local-a run panna "localhost", Docker-la run panna "host.docker.internal" use pannum
    private String dbHost = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : "localhost";
    private String url = "jdbc:mysql://" + dbHost + ":3306/jdbcforme?useSSL=false&allowPublicKeyRetrieval=true";
    private String username = "root";
    private String password = "YOUR_DB_PASSWORD_HERE";

    public LogAnalyzer() {
        ruleManager = new RuleManager();
        System.out.println("Rules loaded: " + ruleManager.getRules().size());
    }

    // Converts changing values into common placeholders
    private String normalizeMessage(String message) {
        message = message.replaceAll("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b", "<IP>");
        message = message.replaceAll("(?i)(user\\s+)(\\d+)", "$1<ID>");
        message = message.replaceAll("(?i)(request[-_ ]?id[:= ]+)([a-zA-Z0-9-]+)", "$1<ID>");
        message = message.replaceAll("\\b\\d{4,}\\b", "<ID>");
        return message;
    }

    private void saveAnomaly(
            String message,
            String level,
            String problem,
            String severity,
            int occurrences,
            String aiSolution) {

        String sql = "INSERT INTO log_anomalies "
                + "(message, level, problem, severity, occurrences, status, ai_solution) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection con = DriverManager.getConnection(url, username, password);
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, message);
            ps.setString(2, level);
            ps.setString(3, problem);
            ps.setString(4, severity);
            ps.setInt(5, occurrences);
            ps.setString(6, "PENDING");
            ps.setString(7, aiSolution);

            ps.executeUpdate();
            System.out.println("Anomaly & AI Solution saved to database");

        } catch (Exception e) {
            System.out.println("Database connection failed");
            e.printStackTrace();
        }
    }

    public void analyze(LogEntry logEntry) {
        String message = logEntry.getMessage();
        String level = logEntry.getLevel();
        String normalizedMessage = normalizeMessage(message);

        errorCount.put(message, errorCount.getOrDefault(message, 0) + 1);

        boolean matched = false;
        String matchedPattern = null;
        ErrorRule matchedRule = null;

        for (ErrorRule rule : ruleManager.getRules()) {
            if (rule.matches(normalizedMessage)) {
                matched = true;
                matchedRule = rule;
                matchedPattern = rule.getProblem();
                break;
            }
        }

        if (matchedPattern != null) {
            patternCount.put(matchedPattern, patternCount.getOrDefault(matchedPattern, 0) + 1);
        }

        if (matched) {
            System.out.println("Level: " + level);
            System.out.println("Problem: " + matchedRule.getProblem());
            System.out.println("Severity: " + matchedRule.getSeverity());

            int occurrences = patternCount.get(matchedPattern);

            // Detect anomaly based on common pattern (3+ times)
            if (occurrences >= 3) {
                System.out.println("ANOMALY: Repeated pattern detected (" + occurrences + " times)");
                System.out.println("Querying Gemini AI for Root Cause & Fix...");

                // Call Gemini AI Service
                String aiSolution = GeminiService.getAiSolution(message, matchedRule.getProblem());
                System.out.println("AI Root Cause & Fix: " + aiSolution);

                saveAnomaly(
                        message,
                        level,
                        matchedRule.getProblem(),
                        matchedRule.getSeverity(),
                        occurrences,
                        aiSolution
                );
            }
        } else {
            System.out.println("Normal log");
        }

        System.out.println("-----------------------------");
    }

    public void resolveAnomaly(int id) {
        String sql = "UPDATE log_anomalies SET status = 'RESOLVED' WHERE id = ?";

        try (
                Connection con = DriverManager.getConnection(url, username, password);
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Anomaly resolved successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void generateReport() {
        String sql = "SELECT COUNT(*) AS total, " +
                     "SUM(severity = 'HIGH') AS high_count, " +
                     "SUM(severity = 'MEDIUM') AS medium_count, " +
                     "SUM(severity = 'LOW') AS low_count " +
                     "FROM log_anomalies";

        try (Connection con = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("===== FINAL REPORT =====");
                System.out.println("Total Anomalies: " + rs.getInt("total"));
                System.out.println("HIGH: " + rs.getInt("high_count"));
                System.out.println("MEDIUM: " + rs.getInt("medium_count"));
                System.out.println("LOW: " + rs.getInt("low_count"));
                System.out.println("========================");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

