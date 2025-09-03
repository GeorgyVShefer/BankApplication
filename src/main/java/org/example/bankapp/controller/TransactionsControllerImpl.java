package org.example.bankapp.controller;

import org.example.bankapp.dto.TransactionRequestDto;
import org.example.bankapp.dto.TransactionResponseDto;
import org.example.bankapp.service.TransactionServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionsControllerImpl {
    private final TransactionServiceImpl transactionService;

    /**
     * Создаёт перевод между картами.
     */
    @PostMapping()
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<TransactionResponseDto> addTransfer(@RequestBody TransactionRequestDto transactionRequestDto) {
        return ok(transactionService.createTransfer(transactionRequestDto));
    }

    /**
     * Возвращает список транзакций для указанной карты (участвовала как отправитель или получатель).
     */
   @GetMapping("/{cardNumber}")
   @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<TransactionResponseDto>> getCardTransactions(
            @PathVariable String cardNumber
    ) {
        return ok(transactionService.getTransactionsByCardId(cardNumber));
    }
}
