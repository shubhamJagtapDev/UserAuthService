package com.jshubhamstore.userauthservice.repositories;

import com.jshubhamstore.userauthservice.models.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findTokenByTokenValue(String tokenValue);

    Optional<Token> findTokenByTokenValueAndExpiryAtGreaterThanEqual(String tokenValue, Date expiryAtIsGreaterThan);
}
