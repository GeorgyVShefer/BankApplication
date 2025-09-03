package org.example.bankapp.mapper;

import org.example.bankapp.dto.CardRequestDto;
import org.example.bankapp.dto.CardResponseDto;
import org.example.bankapp.dto.CardSearchResponse;
import org.example.bankapp.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CardMapper {

    Card requestToCard(CardRequestDto cardRequestDto);

    CardResponseDto cardToCardResponseDto(Card card);
    @Mapping(target = "maskedCardNumber", expression = "java(maskCardNumber(card.getCardNumber()))")
    CardSearchResponse cardToCardSearchResponse(Card card);

    default String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 8) return "****";
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}
