package org.example.bankapp.service;

import org.example.bankapp.dto.TransactionRequestDto;
import org.example.bankapp.entity.Card;
import org.example.bankapp.entity.enums.CardStatus;
import org.example.bankapp.exception.InsufficientFundsException;
import org.example.bankapp.mapper.TransactionMapper;
import org.example.bankapp.repository.CardRepository;
import org.example.bankapp.repository.TransactionRepository;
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

class TransactionServiceImplTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createTransfer_success_updatesBalances() {
        Card from = new Card();
        from.setCardNumber("1111");
        from.setStatus(CardStatus.ACTIVE);
        from.setBalance(new BigDecimal("100.00"));

        Card to = new Card();
        to.setCardNumber("2222");
        to.setStatus(CardStatus.ACTIVE);
        to.setBalance(new BigDecimal("10.00"));

        when(cardRepository.findByCardNumber("1111")).thenReturn(Optional.of(from));
        when(cardRepository.findByCardNumber("2222")).thenReturn(Optional.of(to));

        TransactionRequestDto dto = new TransactionRequestDto("1111", "2222", new BigDecimal("25.00"));

        service.createTransfer(dto);

        assertThat(from.getBalance()).isEqualByComparingTo("75.00");
        assertThat(to.getBalance()).isEqualByComparingTo("35.00");
        verify(cardRepository, times(1)).save(from);
        verify(cardRepository, times(1)).save(to);
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void createTransfer_insufficientFunds_throws() {
        Card from = new Card();
        from.setCardNumber("1111");
        from.setStatus(CardStatus.ACTIVE);
        from.setBalance(new BigDecimal("10.00"));

        Card to = new Card();
        to.setCardNumber("2222");
        to.setStatus(CardStatus.ACTIVE);
        to.setBalance(new BigDecimal("10.00"));

        when(cardRepository.findByCardNumber("1111")).thenReturn(Optional.of(from));
        when(cardRepository.findByCardNumber("2222")).thenReturn(Optional.of(to));

        TransactionRequestDto dto = new TransactionRequestDto("1111", "2222", new BigDecimal("25.00"));

        assertThatThrownBy(() -> service.createTransfer(dto))
                .isInstanceOf(InsufficientFundsException.class);
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void createTransfer_sameCard_throws() {
        Card from = new Card();
        from.setCardNumber("1111");
        from.setStatus(CardStatus.ACTIVE);
        from.setBalance(new BigDecimal("100.00"));

        when(cardRepository.findByCardNumber("1111")).thenReturn(Optional.of(from));

        TransactionRequestDto dto = new TransactionRequestDto("1111", "1111", new BigDecimal("10.00"));

        assertThatThrownBy(() -> service.createTransfer(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ту же карту");
    }
}


