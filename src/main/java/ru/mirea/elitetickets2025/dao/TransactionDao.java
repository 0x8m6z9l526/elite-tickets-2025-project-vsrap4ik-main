package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.mirea.elitetickets2025.entities.Customer;
import ru.mirea.elitetickets2025.entities.Ticket;
import ru.mirea.elitetickets2025.entities.Transaction;
import ru.mirea.elitetickets2025.repositories.TransactionRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TransactionDao {

    private final TransactionRepository transactionRepository;

    public Optional<Transaction> findById(UUID id) {
        return transactionRepository.findById(id);
    }

    public Optional<Transaction> findByTicketId(UUID ticketId) {
        return transactionRepository.findByTicketId(ticketId);
    }

    public Transaction save(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public Transaction createTransaction(Ticket ticket, Customer customer) {
        Transaction transaction = new Transaction();
        transaction.setTicket(ticket);
        transaction.setCustomer(customer);
        transaction.setPurchaseTime(Instant.now());
        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteByTicketId(UUID ticketId) {
        transactionRepository.deleteByTicketId(ticketId);
    }
}
