package com.example.budgeting.service;

import com.example.budgeting.model.Transaction;
import com.example.budgeting.model.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class BudgetingTools {

    private final TransactionService transactionService;

    public BudgetingTools(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public String createTransaction(String description, double amount, String type) {
        try {
            TransactionType txType = "income".equalsIgnoreCase(type) ? TransactionType.INCOME : TransactionType.EXPENSE;
            Transaction tx = new Transaction(description, BigDecimal.valueOf(amount), txType);
            Transaction saved = transactionService.createFromCommand(description); // use service save
            return "Transaction created: ID=" + saved.getId() + ", amount=" + saved.getAmount() + ", type=" + saved.getType();
        } catch (Exception e) {
            return "Error creating transaction: " + e.getMessage();
        }
    }

    public String listTransactions() {
        try {
            List<Transaction> list = transactionService.listAll();
            if (list.isEmpty()) {
                return "No transactions found.";
            }
            StringBuilder sb = new StringBuilder("Transactions:\n");
            for (Transaction tx : list) {
                sb.append("- ID ").append(tx.getId()).append(": ").append(tx.getDescription())
                  .append(" (").append(tx.getAmount()).append(" ").append(tx.getType()).append(")\n");
            }
            return sb.toString();
        } catch (Exception e) {
            return "Error listing transactions: " + e.getMessage();
        }
    }

    public String getTransaction(Long id) {
        try {
            Transaction tx = transactionService.findById(id);
            if (tx == null) {
                return "Transaction not found.";
            }
            return "Transaction: " + tx.getDescription() + " (" + tx.getAmount() + " " + tx.getType() + ")";
        } catch (Exception e) {
            return "Error fetching transaction: " + e.getMessage();
        }
    }
}
