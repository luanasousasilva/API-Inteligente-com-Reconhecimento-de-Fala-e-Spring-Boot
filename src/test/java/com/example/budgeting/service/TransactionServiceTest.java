package com.example.budgeting.service;

import com.example.budgeting.model.Transaction;
import com.example.budgeting.model.TransactionType;
import com.example.budgeting.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TransactionServiceTest {

    private TransactionRepository repository;
    private TransactionService service;

    @BeforeEach
    void setup() {
        repository = mock(TransactionRepository.class);
        when(repository.save(any(Transaction.class))).thenAnswer(i -> i.getArgument(0));
        service = new TransactionService(repository);
    }

    @Test
    void createFromCommand_parsesExpense() {
        String cmd = "add expense 12.50 coffee";

        Transaction t = service.createFromCommand(cmd);

        assertThat(t).isNotNull();
        assertThat(t.getAmount()).isEqualByComparingTo(new BigDecimal("12.50"));
        assertThat(t.getType()).isEqualTo(TransactionType.EXPENSE);
        assertThat(t.getDescription().toLowerCase()).contains("coffee");
    }

    @Test
    void createFromCommand_parsesIncome() {
        String cmd = "add income 1000 salary";

        Transaction t = service.createFromCommand(cmd);

        assertThat(t).isNotNull();
        assertThat(t.getAmount()).isEqualByComparingTo(new BigDecimal("1000"));
        assertThat(t.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(t.getDescription().toLowerCase()).contains("salary");
    }

    @Test
    void createFromCommand_missingAmount_throws() {
        String cmd = "add coffee";
        assertThrows(IllegalArgumentException.class, () -> service.createFromCommand(cmd));
    }
}
