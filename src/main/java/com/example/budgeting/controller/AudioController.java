package com.example.budgeting.controller;

import com.example.budgeting.model.Transaction;
import com.example.budgeting.service.AiCommandService;
import com.example.budgeting.service.OpenAiIntentService;
import com.example.budgeting.service.SpeechService;
import com.example.budgeting.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AudioController {

    private final SpeechService speechService;
    private final TransactionService transactionService;

    @Autowired(required = false)
    @Nullable
    private OpenAiIntentService intentService;

    @Autowired(required = false)
    @Nullable
    private AiCommandService aiCommandService;

    public AudioController(SpeechService speechService, TransactionService transactionService) {
        this.speechService = speechService;
        this.transactionService = transactionService;
    }

    @PostMapping(value = "/audio", consumes = {"multipart/form-data"})
    public ResponseEntity<?> uploadAudio(@RequestParam("file") MultipartFile file) throws IOException {
        // save to temp file
        File temp = Files.createTempFile("upload-", file.getOriginalFilename()).toFile();
        file.transferTo(temp);

        String transcription = speechService.transcribe(temp);

        Map<String, Object> resp = new HashMap<>();
        resp.put("transcription", transcription);

        // Use AI service if available, otherwise fallback
        if (aiCommandService != null) {
            try {
                String aiResponse = aiCommandService.processCommand(transcription);
                resp.put("ai_response", aiResponse);
            } catch (Exception e) {
                resp.put("ai_error", e.getMessage());
            }
        }

        // Always try to create a transaction from the command
        try {
            var created = transactionService.createFromCommand(transcription);
            resp.put("transaction", created);
        } catch (Exception e) {
            resp.put("parse_error", e.getMessage());
        }

        // cleanup
        temp.delete();

        return ResponseEntity.ok(resp);
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(transactionService.listAll());
    }

    @GetMapping("/transactions/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Transaction t = transactionService.findById(id);
        if (t == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(t);
    }
}
