package com.example.budgeting.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class OpenAiSpeechService implements SpeechService {

    private final String apiKey;
    private final HttpClient http;
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiSpeechService(String apiKey) {
        this.apiKey = apiKey;
        this.http = HttpClient.newHttpClient();
    }

    @Override
    public String transcribe(File audioFile) throws IOException {
        try {
            String boundary = "----Boundary" + System.currentTimeMillis();
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            // --boundary\r\nContent-Disposition: form-data; name="file"; filename="audio.wav"\r\nContent-Type: application/octet-stream\r\n\r\n<file-bytes>\r\n
            String header = "--" + boundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"file\"; filename=\"audio.wav\"\r\n"
                    + "Content-Type: application/octet-stream\r\n\r\n";
            out.write(header.getBytes(StandardCharsets.UTF_8));

            try (FileInputStream fis = new FileInputStream(audioFile)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = fis.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));

            String modelPart = "--" + boundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"model\"\r\n\r\n"
                    + "whisper-1\r\n";
            out.write(modelPart.getBytes(StandardCharsets.UTF_8));

            String end = "--" + boundary + "--\r\n";
            out.write(end.getBytes(StandardCharsets.UTF_8));

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/audio/transcriptions"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray()))
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                JsonNode root = mapper.readTree(resp.body());
                if (root.has("text")) return root.get("text").asText();
                if (root.has("transcript")) return root.get("transcript").asText();
                return root.toString();
            } else {
                throw new IOException("OpenAI transcription failed: " + resp.statusCode() + " - " + resp.body());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted", e);
        }
    }
}
