package org.example.bankapp.dto;

import org.example.bankapp.entity.enums.CardStatus;

public record CardSearchRequest(
        String searchTerm,
        CardStatus status
) {}
