package com.example.budgeting.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

@Service
public class AiCommandService {

    @Nullable
    private final ChatClient chatClient;
    private final String apiKey;
    private final OpenAiIntentService intentService;
    private final TransactionService transactionService;

    public AiCommandService(@Nullable ChatClient chatClient, @Value("${spring.ai.openai.api-key:}") String apiKey,
                           OpenAiIntentService intentService, TransactionService transactionService) {
        this.chatClient = chatClient;
        this.apiKey = apiKey;
        this.intentService = intentService;
        this.transactionService = transactionService;
    }

    /**
     * Process a voice command: transcription -> intent -> execute -> respond
     */
    public String processCommand(String transcription) {
        // If no API key, use fallback
        if (apiKey == null || apiKey.isBlank() || "DUMMY".equals(apiKey)) {
            return processCommandFallback(transcription);
        }

        // If ChatClient is available, try to use it
        if (chatClient != null) {
            try {
                String response = chatClient.prompt()
                        .user("User said: '" + transcription + "'. Interpret their intent and respond with what action was taken. Be concise.")
                        .call()
                        .content();
                return response;
            } catch (Exception e) {
                // fall through to fallback
            }
        }

        return processCommandFallback(transcription);
    }

    private String processCommandFallback(String transcription) {
        try {
            Intent intent = intentService.interpret(transcription);
            if (intent == null || intent.getAction() == null) {
                return "Sorry, I didn't understand that command.";
            }

            if ("create".equalsIgnoreCase(intent.getAction())) {
                var tx = transactionService.createFromCommand(transcription);
                return "Created " + tx.getType().toString().toLowerCase() + " of " + tx.getAmount() + " for: " + tx.getDescription();
            } else if ("list".equalsIgnoreCase(intent.getAction())) {
                var list = transactionService.listAll();
                if (list.isEmpty()) {
                    return "No transactions found.";
                }
                StringBuilder sb = new StringBuilder("You have " + list.size() + " transaction(s): ");
                for (var tx : list) {
                    sb.append(tx.getAmount()).append(" ").append(tx.getType()).append(", ");
                }
                return sb.toString();
            } else if ("get".equalsIgnoreCase(intent.getAction()) && intent.getId() != null) {
                var tx = transactionService.findById(intent.getId());
                if (tx == null) {
                    return "Transaction not found.";
                }
                return "Transaction: " + tx.getDescription() + " (" + tx.getAmount() + " " + tx.getType() + ")";
            }
            return "Command executed.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
