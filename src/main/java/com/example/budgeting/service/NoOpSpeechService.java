package com.example.budgeting.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class NoOpSpeechService implements SpeechService {

    @Value("${OPENAI_API_KEY:}")
    private String openAiKey;

    @Override
    public String transcribe(File audioFile) throws IOException {
        // Simple fallback transcription for development: when OPENAI_API_KEY is not set,
        // return a sample command. When set, still return a placeholder so the project compiles
        // and can be extended to call real speech-to-text.
        if (openAiKey == null || openAiKey.isBlank()) {
            return "add expense 12.50 coffee";
        }
        return "add expense 12.50 coffee"; // placeholder for real AI integration
    }
}
