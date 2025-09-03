package org.example.bankapp.dto;

import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(
        @NotNull(message = "Статус карты обязателен")
        String status) {
}
