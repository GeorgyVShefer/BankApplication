package org.example.bankapp.service;

import org.example.bankapp.dto.TransactionRequestDto;
import org.example.bankapp.dto.TransactionResponseDto;
import org.example.bankapp.entity.Card;
import org.example.bankapp.entity.Transaction;
import org.example.bankapp.exception.CardNotFoundException;
import org.example.bankapp.exception.InsufficientFundsException;
import org.example.bankapp.mapper.TransactionMapper;
import org.example.bankapp.repository.CardRepository;
import org.example.bankapp.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис, отвечающий за переводы и получение транзакций.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    /**
     * Возвращает список транзакций, где карта участвовала как отправитель или получатель.
     * @param cardNumber номер карты
     * @return список транзакций в виде DTO
     */
    public List<TransactionResponseDto> getTransactionsByCardId(String cardNumber) {
        log.info("Получение транзакций для карты: {}", cardNumber);
        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        List<TransactionResponseDto> transactions = transactionRepository.findByFromCardOrToCard(card, card)
                .stream()
                .map(transactionMapper::toDto)
                .collect(Collectors.toList());

        log.info("Найдено {} транзакций по карте {}", transactions.size(), cardNumber);
        return transactions;
    }

    /**
     * Создаёт перевод между картами с проверкой баланса.
     * @param transactionRequestDto запрос перевода
     * @return сохранённая транзакция как DTO
     */
    @Transactional
    public TransactionResponseDto createTransfer(TransactionRequestDto transactionRequestDto) {
        log.info("Создание перевода: {} -> {} на сумму {}",
                transactionRequestDto.fromCardNumber(), transactionRequestDto.toCardNumber(), transactionRequestDto.amount());

        if (transactionRequestDto.fromCardNumber().equals(transactionRequestDto.toCardNumber())) {
            log.warn("Попытка перевода на ту же карту: {}", transactionRequestDto.fromCardNumber());
            throw new IllegalArgumentException("Нельзя перевести на ту же карту");
        }

        if (transactionRequestDto.amount().compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Некорректная сумма перевода: {}", transactionRequestDto.amount());
            throw new IllegalArgumentException("Сумма перевода должна быть положительной");
        }

        Card fromCard = cardRepository.findByCardNumber(transactionRequestDto.fromCardNumber())
                .orElseThrow(() -> {
                    log.warn("Карта отправителя не найдена: {}", transactionRequestDto.fromCardNumber());
                    return new CardNotFoundException("Карта отправителя не найдена: " + transactionRequestDto.fromCardNumber());
                });

        Card toCard = cardRepository.findByCardNumber(transactionRequestDto.toCardNumber())
                .orElseThrow(() -> {
                    log.warn("Карта получателя не найдена: {}", transactionRequestDto.toCardNumber());
                    return new CardNotFoundException("Карта получателя не найдена: " + transactionRequestDto.toCardNumber());
                });

        if (fromCard.getBalance().compareTo(transactionRequestDto.amount()) < 0) {
            log.warn("Недостаточно средств на карте {}: баланс {}, требуется {}",
                    transactionRequestDto.fromCardNumber(), fromCard.getBalance(), transactionRequestDto.amount());
            throw new InsufficientFundsException("Недостаточно средств на карте: " + transactionRequestDto.fromCardNumber());
        }

        fromCard.setBalance(fromCard.getBalance().subtract(transactionRequestDto.amount()));
        toCard.setBalance(toCard.getBalance().add(transactionRequestDto.amount()));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        Transaction transaction = new Transaction();
        transaction.setFromCard(fromCard);
        transaction.setToCard(toCard);
        transaction.setAmount(transactionRequestDto.amount());
        transaction.setTimestamp(LocalDateTime.now());

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Перевод выполнен успешно: транзакция ID = {}", savedTransaction.getId());

        return new TransactionResponseDto(savedTransaction);
    }
}
