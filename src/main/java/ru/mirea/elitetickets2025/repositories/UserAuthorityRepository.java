package ru.mirea.elitetickets2025.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.mirea.elitetickets2025.entities.UserAuthority;
import ru.mirea.elitetickets2025.entities.UserAuthorityId;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserAuthorityRepository extends JpaRepository<UserAuthority, UserAuthorityId> {
    List<UserAuthority> findByIdAccountId(UUID accountId);
}

