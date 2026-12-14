package com.budgetplanner.backend.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    private final String userId = "user123";
    private final UUID transactionId = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransactionService service;

    private TransactionController.CreateRequest createRequest() {
        return new TransactionController.CreateRequest(
                TransactionType.INCOME,
                new BigDecimal("100.00"),
                LocalDate.of(2026, 12, 14),
                "Gehalt",
                "Arbeit"
        );
    }

    @Test
    void shouldAddTransaction() throws Exception {
        var request = createRequest();

        when(service.add(eq(userId), any(), any(), any(), any(), any()))
                .thenReturn(null);

        mockMvc.perform(
                post("/api/transactions")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isCreated());

        verify(service).add(
                eq(userId),
                eq(request.type()),
                eq(request.amount()),
                eq(request.date()),
                eq(request.description()),
                eq(request.category())
        );
    }

    @Test
    void shouldReturnAllTransactions() throws Exception {
        when(service.list(userId)).thenReturn(List.of());

        mockMvc.perform(
                        get("/api/transactions")
                                .header("X-User-Id", userId)
                )
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(service).list(userId);
    }

    @Test
    void shouldReturnBalance() throws Exception {
        when(service.balance(userId))
                .thenReturn(new BigDecimal("500.00"));

        mockMvc.perform(
                        get("/api/balance")
                                .header("X-User-Id", userId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500.00));

        verify(service).balance(userId);
    }

    @Test
    void shouldUpdateTransaction() throws Exception {
        var request = createRequest();

        when(service.update(
                eq(userId),
                eq(transactionId),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(null);

        mockMvc.perform(
                put("/api/transactions/" + transactionId)
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isOk());

        verify(service).update(
                eq(userId),
                eq(transactionId),
                eq(request.type()),
                eq(request.amount()),
                eq(request.date()),
                eq(request.description()),
                eq(request.category())
        );
    }

    @Test
    void shouldDeleteTransaction() throws Exception {
        mockMvc.perform(
                delete("/api/transactions/" + transactionId)
                        .header("X-User-Id", userId)
        ).andExpect(status().isNoContent());

        verify(service).delete(userId, transactionId);
    }

    @Test
    void shouldReturnBadRequestWhenIllegalArgumentExceptionOccurs()
            throws Exception {
        when(service.balance(userId))
                .thenThrow(new IllegalArgumentException("Ungültige Anfrage"));

        mockMvc.perform(
                        get("/api/balance")
                                .header("X-User-Id", userId)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Ungültige Anfrage"));
    }

    // 7. Fehlender User-Header beim Abrufen
    @Test
    void shouldReturnBadRequestWhenUserIdHeaderIsMissing() throws Exception {
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isBadRequest());

        verify(service, never()).list(any());
    }

    // 8. Fehlender User-Header beim Erstellen
    @Test
    void shouldReturnBadRequestWhenCreatingWithoutUserId() throws Exception {
        var request = createRequest();

        mockMvc.perform(
                post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isBadRequest());

        verify(service, never()).add(
                any(), any(), any(), any(), any(), any()
        );
    }

    // 9. Ungültige UUID beim Löschen
    @Test
    void shouldReturnBadRequestWhenDeletingWithInvalidUUID() throws Exception {
        mockMvc.perform(
                delete("/api/transactions/invalid-id")
                        .header("X-User-Id", userId)
        ).andExpect(status().isBadRequest());

        verify(service, never()).delete(any(), any());
    }

    // 10. Ungültige UUID beim Aktualisieren
    @Test
    void shouldReturnBadRequestWhenUpdatingWithInvalidUUID()
            throws Exception {
        var request = createRequest();

        mockMvc.perform(
                put("/api/transactions/invalid-id")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isBadRequest());

        verify(service, never()).update(
                any(), any(), any(), any(), any(), any(), any()
        );
    }

    // 11. Fehler beim Erstellen einer Transaktion
    @Test
    void shouldReturnBadRequestWhenAddingTransactionFails()
            throws Exception {
        var request = createRequest();

        when(service.add(eq(userId), any(), any(), any(), any(), any()))
                .thenThrow(
                        new IllegalArgumentException(
                                "Ungültiger Transaktionsbetrag"
                        )
                );

        mockMvc.perform(
                        post("/api/transactions")
                                .header("X-User-Id", userId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.error")
                                .value("Ungültiger Transaktionsbetrag")
                );
    }

    // 12. Fehler beim Aktualisieren einer Transaktion
    @Test
    void shouldReturnBadRequestWhenUpdatingTransactionFails()
            throws Exception {
        var request = createRequest();

        when(service.update(
                eq(userId),
                eq(transactionId),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenThrow(
                new IllegalArgumentException("Transaktion nicht gefunden")
        );

        mockMvc.perform(
                        put("/api/transactions/" + transactionId)
                                .header("X-User-Id", userId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.error").value("Transaktion nicht gefunden")
                );
    }

    // 13. Fehler beim Löschen einer Transaktion
    @Test
    void shouldReturnBadRequestWhenDeletingTransactionFails()
            throws Exception {
        doThrow(new IllegalArgumentException("Transaktion nicht gefunden"))
                .when(service).delete(userId, transactionId);

        mockMvc.perform(
                        delete("/api/transactions/" + transactionId)
                                .header("X-User-Id", userId)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.error").value("Transaktion nicht gefunden")
                );
    }

    // 14. Leere Transaktionsliste
    @Test
    void shouldReturnEmptyTransactionList() throws Exception {
        when(service.list(userId)).thenReturn(List.of());

        mockMvc.perform(
                        get("/api/transactions")
                                .header("X-User-Id", userId)
                )
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    // 15. Negativer Betrag wird abgelehnt
    @Test
    void shouldRejectNegativeTransactionAmount() throws Exception {
        var request = new TransactionController.CreateRequest(
                TransactionType.EXPENSE,
                new BigDecimal("-100.00"),
                LocalDate.of(2026, 12, 14),
                "Einkauf",
                "Lebensmittel"
        );

        when(service.add(eq(userId), any(), any(), any(), any(), any()))
                .thenThrow(
                        new IllegalArgumentException(
                                "Betrag muss positiv sein"
                        )
                );

        mockMvc.perform(
                        post("/api/transactions")
                                .header("X-User-Id", userId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.error").value("Betrag muss positiv sein")
                );
    }
}
