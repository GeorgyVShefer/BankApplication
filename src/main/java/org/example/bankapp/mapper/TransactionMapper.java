package org.example.bankapp.mapper;

import org.example.bankapp.dto.TransactionResponseDto;
import org.example.bankapp.entity.Transaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")

public interface TransactionMapper {

    TransactionResponseDto toDto(Transaction transaction);

}
