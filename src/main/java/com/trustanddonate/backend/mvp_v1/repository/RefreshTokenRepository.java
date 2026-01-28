package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RefreshToken;
import com.trustanddonate.backend.mvp_v1.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    
    @Transactional
    void deleteAllByUser(User user);

    
    @Transactional
    void deleteByToken(String token);
}
