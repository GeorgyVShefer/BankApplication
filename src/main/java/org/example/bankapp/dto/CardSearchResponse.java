package org.example.bankapp.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardSearchResponse(
        Long id,
        String maskedCardNumber,
        String status,
        BigDecimal balance,
        LocalDate expirationDate
) {}
