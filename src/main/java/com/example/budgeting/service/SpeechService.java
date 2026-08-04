package com.example.budgeting.service;

import java.io.File;
import java.io.IOException;

public interface SpeechService {
    /**
     * Transcribe audio file to text. Implementations may call external AI services.
     */
    String transcribe(File audioFile) throws IOException;
}
