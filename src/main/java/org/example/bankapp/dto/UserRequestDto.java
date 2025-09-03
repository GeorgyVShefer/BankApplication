package org.example.bankapp.dto;

public record UserRequestDto(String username,
                             String password,
                             String roleId) {
}

