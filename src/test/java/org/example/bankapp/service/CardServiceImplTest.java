package org.example.bankapp.service;

import org.example.bankapp.dto.CardResponseDto;
import org.example.bankapp.dto.StatusChangeRequest;
import org.example.bankapp.entity.Card;
import org.example.bankapp.entity.enums.CardStatus;
import org.example.bankapp.exception.EntityNotFoundException;
import org.example.bankapp.mapper.CardMapper;
import org.example.bankapp.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getCardBalance_activeCard_success() {
        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(new BigDecimal("123.45"));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        assertThat(service.getCardBalance(1L)).isEqualByComparingTo("123.45");
    }

    @Test
    void getCardBalance_notFound_throws() {
        when(cardRepository.findById(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getCardBalance(2L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void changeCardStatus_ok() {
        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(inv -> inv.getArgument(0));

        StatusChangeRequest req = new StatusChangeRequest("BLOCKED");
        when(cardMapper.cardToCardResponseDto(any())).thenAnswer(inv -> new CardResponseDto(inv.getArgument(0)));

        CardResponseDto result = service.changeCardStatus(1L, req);
        assertThat(result).isNotNull();
        assertThat(card.getStatus()).isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    void changeCardStatus_sameStatus_throws() {
        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        StatusChangeRequest req = new StatusChangeRequest("ACTIVE");

        assertThatThrownBy(() -> service.changeCardStatus(1L, req))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("уже имеет статус");
    }
}


