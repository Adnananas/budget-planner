package com.budgetplanner.backend.transaction;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction add(@RequestHeader("X-User-Id") String userId,
                           @RequestBody CreateRequest request) {
        return service.add(userId, request.type(), request.amount(),
                request.date(), request.description(), request.category());
    }

    @GetMapping("/transactions")
    public List<Transaction> list(@RequestHeader("X-User-Id") String userId) {
        return service.list(userId);
    }

    @GetMapping("/balance")
    public Map<String, BigDecimal> balance(@RequestHeader("X-User-Id") String userId) {
        return Map.of("balance", service.balance(userId));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @PutMapping("/transactions/{id}")
    public Transaction update(@RequestHeader("X-User-Id") String userId,
                              @PathVariable UUID id, @RequestBody CreateRequest request) {
        return service.update(userId, id, request.type(), request.amount(),
                request.date(), request.description(), request.category());
    }

    @DeleteMapping("/transactions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader("X-User-Id") String userId, @PathVariable UUID id) {
        service.delete(userId, id);
    }

    public record CreateRequest(TransactionType type, BigDecimal amount,
                                LocalDate date, String description, String category) {
    }

}
