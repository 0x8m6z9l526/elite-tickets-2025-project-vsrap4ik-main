package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mirea.elitetickets2025.entities.Account;
import ru.mirea.elitetickets2025.entities.Worker;
import ru.mirea.elitetickets2025.models.enums.Roles;
import ru.mirea.elitetickets2025.repositories.WorkerRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WorkerDao {

    private final WorkerRepository workerRepository;

    public Optional<Worker> findById(UUID accountId) {
        return workerRepository.findById(accountId);
    }

    public Worker save(Worker worker) {
        return workerRepository.save(worker);
    }

    public Worker createWorker(Account account, Roles role) {
        Worker worker = new Worker();
        worker.setAccount(account);
        worker.setId(account.getId());
        worker.setRole(role);
        return workerRepository.save(worker);
    }
}

