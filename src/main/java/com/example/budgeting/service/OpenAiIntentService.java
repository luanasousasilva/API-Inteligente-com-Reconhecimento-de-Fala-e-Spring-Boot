package com.example.budgeting.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class OpenAiIntentService {

    private final String apiKey;
    private final HttpClient http;
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiIntentService(String apiKey) {
        this.apiKey = apiKey;
        this.http = HttpClient.newHttpClient();
    }

    /**
     * Send the transcription to OpenAI chat completions and expect a strict JSON object with
     * fields: action (create/list/get), amount, type, description, id.
     */
    public Intent interpret(String transcription) throws IOException {
        // if no API key is configured, do a local/simple interpretation
        if (apiKey == null || apiKey.isBlank()) {
            Intent fallback = new Intent();
            String lower = transcription.toLowerCase();
            if (lower.contains("add") || lower.contains("expense") || lower.contains("pay") || lower.contains("pagar")) {
                fallback.setAction("create");
                // try to extract amount
                var m = java.util.regex.Pattern.compile("([0-9]+(?:[.,][0-9]{1,2})?)").matcher(transcription);
                if (m.find()) {
                    fallback.setAmount(m.group(1).replace(',', '.'));
                }
                // description: remove numbers
                fallback.setDescription(transcription.replaceAll("([0-9]+(?:[.,][0-9]{1,2})?)",""));
            } else if (lower.contains("list") || lower.contains("show") || lower.contains("listar") ) {
                fallback.setAction("list");
            }
            return fallback;
        }

        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", "gpt-3.5-turbo");

            String system = "You are an assistant that extracts a single JSON object representing the user's intent from a transcription. Respond with ONLY a single JSON object and nothing else. Schema: {\"action\": \"create|list|get\", \"amount\": \"12.50\", \"type\": \"expense|income\", \"description\": \"...\", \"id\": 123 }. Omit keys that do not apply.";
            String user = "Transcription: " + transcription;

            Map<String,Object> msgSystem = new HashMap<>(); msgSystem.put("role","system"); msgSystem.put("content", system);
            Map<String,Object> msgUser = new HashMap<>(); msgUser.put("role","user"); msgUser.put("content", user);

            body.put("messages", new Object[]{msgSystem, msgUser});
            String requestJson = mapper.writeValueAsString(body);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                JsonNode root = mapper.readTree(resp.body());
                JsonNode choices = root.get("choices");
                if (choices != null && choices.isArray() && choices.size() > 0) {
                    JsonNode message = choices.get(0).get("message");
                    if (message != null && message.has("content")) {
                        String content = message.get("content").asText();
                        // try parse content as JSON
                        try {
                            Intent intent = mapper.readValue(content, Intent.class);
                            return intent;
                        } catch (Exception ex) {
                            // fallback: naive parsing
                            Intent fallback = new Intent();
                            String lower = transcription.toLowerCase();
                            if (lower.contains("add") || lower.contains("expense") || lower.contains("pay")) {
                                fallback.setAction("create");
                            } else if (lower.contains("list") || lower.contains("show")) {
                                fallback.setAction("list");
                            }
                            return fallback;
                        }
                    }
                }
                throw new IOException("No choices in OpenAI response: " + resp.body());
            } else {
                throw new IOException("OpenAI chat failed: " + resp.statusCode() + " - " + resp.body());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted", ex);
        }
    }
}
