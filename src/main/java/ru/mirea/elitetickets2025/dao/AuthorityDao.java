package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mirea.elitetickets2025.entities.Authority;
import ru.mirea.elitetickets2025.entities.UserAuthority;
import ru.mirea.elitetickets2025.entities.UserAuthorityId;
import ru.mirea.elitetickets2025.models.enums.Roles;
import ru.mirea.elitetickets2025.repositories.AuthorityRepository;
import ru.mirea.elitetickets2025.repositories.UserAuthorityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthorityDao {

    private final AuthorityRepository authorityRepository;
    private final UserAuthorityRepository userAuthorityRepository;

    public Optional<Authority> findByRole(Roles role) {
        return authorityRepository.findByAuthority(role);
    }

    public List<UserAuthority> findUserAuthoritiesByAccountId(UUID accountId) {
        return userAuthorityRepository.findByIdAccountId(accountId);
    }

    public UserAuthority createUserAuthority(UUID accountId, Integer authorityId) {
        UserAuthorityId id = new UserAuthorityId();
        id.setAccountId(accountId);
        id.setAuthorityId(authorityId);

        UserAuthority userAuthority = new UserAuthority();
        userAuthority.setId(id);

        return userAuthorityRepository.save(userAuthority);
    }
}

