package org.example.bankapp.repository;

import org.example.bankapp.entity.Card;
import org.example.bankapp.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromCardOrToCard(Card fromCard, Card toCard);
}
