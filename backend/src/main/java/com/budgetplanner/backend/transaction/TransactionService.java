package com.budgetplanner.backend.transaction;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class TransactionService {

    private final Map<String, List<Transaction>> store = new ConcurrentHashMap<>();

    private Transaction build(UUID id, TransactionType type, BigDecimal amount,
                              LocalDate date, String description, String category) {
        if (type == null) {
            throw new IllegalArgumentException("Type is required");
        }
        if (amount == null) {
            throw new IllegalArgumentException("Amount is required");
        }
        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_UP);
        if (rounded.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (type == TransactionType.EXPENSE && (category == null || category.isBlank())) {
            throw new IllegalArgumentException("An expense needs a category");
        }
        LocalDate effectiveDate = date != null ? date : LocalDate.now();
        return new Transaction(id, type, rounded, effectiveDate, description, category);
    }

    public Transaction add(String userId, TransactionType type, BigDecimal amount,
                           LocalDate date, String description, String category) {
        Transaction transaction = build(UUID.randomUUID(), type, amount, date, description, category);
        store.computeIfAbsent(userId, id -> new CopyOnWriteArrayList<>()).add(transaction);
        return transaction;
    }

    public Transaction update(String userId, UUID id, TransactionType type, BigDecimal amount,
                              LocalDate date, String description, String category) {
        List<Transaction> list = store.getOrDefault(userId, new CopyOnWriteArrayList<>());
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equals(id)) {
                Transaction updated = build(id, type, amount, date, description, category);
                list.set(i, updated);
                return updated;
            }
        }
        throw new IllegalArgumentException("Transaction not found");
    }

    public void delete(String userId, UUID id) {
        boolean removed = store.getOrDefault(userId, new CopyOnWriteArrayList<>())
                .removeIf(t -> t.id().equals(id));
        if (!removed) {
            throw new IllegalArgumentException("Transaction not found");
        }
    }

    public List<Transaction> list(String userId) {
        return store.getOrDefault(userId, List.of()).stream()
                .sorted(Comparator.comparing(Transaction::date).reversed())
                .toList();
    }

    public BigDecimal balance(String userId) {
        return store.getOrDefault(userId, List.of()).stream()
                .map(t -> t.type() == TransactionType.INCOME ? t.amount() : t.amount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
