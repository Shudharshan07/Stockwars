package com.github.shudharshan07.stockwars.refresh;

import com.github.shudharshan07.stockwars.user.Users;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshRepo extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByUser(Users user);

    Optional<RefreshToken> findByToken(String token);

    @Transactional
    int deleteByToken(String token);

    void deleteByUser(Users user);
}