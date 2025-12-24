package ru.mirea.elitetickets2025.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.mirea.elitetickets2025.entities.Authority;
import ru.mirea.elitetickets2025.models.enums.Roles;

import java.util.Optional;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority, Integer> {

    @Query(value = "SELECT * FROM authorities WHERE authority = CAST(:role AS roles)", nativeQuery = true)
    Optional<Authority> findByAuthority(@Param("role") String role);

    default Optional<Authority> findByAuthority(Roles role) {
        return findByAuthority(role.name());
    }
}
