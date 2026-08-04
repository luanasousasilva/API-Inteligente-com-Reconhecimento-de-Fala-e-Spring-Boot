package com.example.budgeting.controller;

import com.example.budgeting.model.Transaction;
import com.example.budgeting.service.SpeechService;
import com.example.budgeting.service.TransactionService;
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

        Transaction created = transactionService.createFromCommand(transcription);

        Map<String, Object> resp = new HashMap<>();
        resp.put("transcription", transcription);
        resp.put("transaction", created);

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
