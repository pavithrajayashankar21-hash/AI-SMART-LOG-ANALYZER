package com.smartlog;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

public class GeminiService {

    private static final String API_KEY = "YOUR_GEMINI_API_KEY_HERE";
    private static final String HOST = "generativelanguage" + "." + "google" + "apis" + "." + "com";
    private static final String API_URL = "https://" + HOST + "/v1beta/interactions";

    public static String getAiSolution(String errorLogLine, String detectedProblem) {
        try {
            // Simple RAG: Local troubleshooting guide irundha adhaiyum padikkum
            String runbookContext = "";
            Path runbookPath = Path.of("runbook.txt");
            if (Files.exists(runbookPath)) {
                runbookContext = "Use this past troubleshooting guide if relevant:\n"
                        + Files.readString(runbookPath) + "\n\n";
            }

            String prompt = runbookContext
                    + "Detected Pattern: " + detectedProblem + "\n"
                    + "Explain the root cause and exact fix in 2 short lines for this server error log: "
                    + errorLogLine;

            String safePrompt = prompt.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");

            // Official Google Interactions API JSON format
            String jsonBody = "{ \"model\": \"gemini-helium\", \"input\": \"" + safePrompt + "\" }";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", API_KEY)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return "API Error (" + response.statusCode() + "): " + response.body();
            }

            return extractTextFromJson(response.body());

        } catch (Exception e) {
            return "AI Analysis Failed: " + e.getMessage();
        }
    }

 private static String extractTextFromJson(String json) {
        int textIdx = json.indexOf("\"text\":");
        if (textIdx == -1) return json;
        int colonIdx = json.indexOf(":", textIdx);
        int start = json.indexOf("\"", colonIdx) + 1;
        StringBuilder result = new StringBuilder();
        boolean escape = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escape) {
                if (c == 'n') result.append(" ");
                else if (c == '"') result.append('"');
                else if (c == '\\') result.append('\\');
                else result.append(c);
                escape = false;
            } else {
                if (c == '\\') escape = true;
                else if (c == '"') break;
                else result.append(c);
            }
        }
        return result.toString().trim();
    }

 
  
}

