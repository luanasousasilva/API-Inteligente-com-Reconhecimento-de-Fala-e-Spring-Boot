package com.example.budgeting.service;

import com.example.budgeting.model.Transaction;
import com.example.budgeting.model.TransactionType;
import com.example.budgeting.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction createFromCommand(String command) {
        // Very small parser: look for amount and whether it's expense/income
        if (command == null) throw new IllegalArgumentException("command is null");

        Pattern amountPattern = Pattern.compile("([0-9]+(?:[.,][0-9]{1,2})?)");
        Matcher m = amountPattern.matcher(command);

        BigDecimal amount = BigDecimal.ZERO;
        if (m.find()) {
            String raw = m.group(1).replace(',', '.');
            amount = new BigDecimal(raw);
        }

        TransactionType type = TransactionType.EXPENSE;
        String lower = command.toLowerCase();
        if (lower.contains("income") || lower.contains("receita") || lower.contains("receive") || lower.contains("received")) {
            type = TransactionType.INCOME;
        }

        // description = command without amount and verbs
        String description = command.replaceAll(amountPattern.pattern(), "").trim();

        if (description.length() > 200) description = description.substring(0, 200);

        Transaction t = new Transaction(description, amount, type);
        return repository.save(t);
    }

    public List<Transaction> listAll() {
        return repository.findAll();
    }

    public Transaction findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}
