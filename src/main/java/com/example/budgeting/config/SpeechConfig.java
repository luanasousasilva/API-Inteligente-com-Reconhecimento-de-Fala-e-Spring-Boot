package com.example.budgeting.config;

import com.example.budgeting.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpeechConfig {

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    @Bean
    public SpeechService speechService() {
        if (apiKey != null && !apiKey.isBlank()) {
            return new OpenAiSpeechService(apiKey);
        }
        return new NoOpSpeechService();
    }

    @Bean
    public OpenAiIntentService openAiIntentService() {
        // always register a bean; when apiKey is empty the service will fallback to local parsing
        return new OpenAiIntentService(apiKey == null ? "" : apiKey);
    }
}
