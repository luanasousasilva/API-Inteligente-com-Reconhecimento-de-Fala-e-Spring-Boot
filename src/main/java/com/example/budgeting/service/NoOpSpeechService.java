package com.example.budgeting.service;

import java.io.File;
import java.io.IOException;

/**
 * Fallback speech service used when no OpenAI key is configured.
 * Kept simple to allow local development without external API calls.
 */
public class NoOpSpeechService implements SpeechService {

    @Override
    public String transcribe(File audioFile) throws IOException {
        return "add expense 12.50 coffee"; // development placeholder
    }
}
