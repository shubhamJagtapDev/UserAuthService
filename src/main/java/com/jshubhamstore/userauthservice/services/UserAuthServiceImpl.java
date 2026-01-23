package com.jshubhamstore.userauthservice.services;

import com.jshubhamstore.userauthservice.exceptions.PasswordMismatchException;
import com.jshubhamstore.userauthservice.exceptions.TokenInvalidException;
import com.jshubhamstore.userauthservice.models.State;
import com.jshubhamstore.userauthservice.models.Token;
import com.jshubhamstore.userauthservice.models.User;
import com.jshubhamstore.userauthservice.repositories.TokenRepository;
import com.jshubhamstore.userauthservice.repositories.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class UserAuthServiceImpl implements UserAuthService {
    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final SecretKey jwths256macAlgorithmSigningSecretKey;

    @Autowired
    public UserAuthServiceImpl(UserRepository userRepository,
                               BCryptPasswordEncoder encoder, TokenRepository tokenRepository, SecretKey jwths256macAlgorithmSigningSecretKey) {
        this.userRepository = userRepository;
        this.passwordEncoder = encoder;
        this.tokenRepository = tokenRepository;
        this.jwths256macAlgorithmSigningSecretKey = jwths256macAlgorithmSigningSecretKey;
    }

    @Override
    public User signUp(String name, String email, String rawPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if(optionalUser.isPresent()) {
            // redirect to the login page
            return optionalUser.get();
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // Use BCrypt encoder to encode the password
        String encodedPassword = passwordEncoder.encode(rawPassword);
        user.setPassword(encodedPassword);

        return userRepository.save(user);
    }

    @Override
    public Token login(String email, String rawPassword) throws PasswordMismatchException {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if(optionalUser.isEmpty()) {
            // redirect the user to sign-up page
            return null;
        }
        User user = optionalUser.get();
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            // Login unsuccessful due to invalid password passed by user
            throw new PasswordMismatchException("Login unsuccessful due to incorrect password passed by user");
        }
        // TODO To have only two active sessions check tokens table if there at most two tokens for this user if the token limit is exceeded then redirect the user
        // login successful

        // Generate Token and save in DB
        Token token = new Token();
        token.setUser(user);

        // Generate a JWT Token using JJWT library -> Created a bean for Secret Key for the signature algo
        // in SecurityConfig file

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 30);
        Date expiryDateAfter30Days = calendar.getTime();
        Long expiryDateInEpochTime = expiryDateAfter30Days.getTime();

        // Create the payload using user details
        Map<String, Object> payloadClaims = new HashMap<>();
        payloadClaims.put("iss", "jshubhamstore.com");
        payloadClaims.put("userId", user.getId().toString());
        payloadClaims.put("exp", expiryDateInEpochTime);
        payloadClaims.put("roles", user.getRoles());

        String jwtTokenString = Jwts.builder()
                .claims(payloadClaims)
                .signWith(jwths256macAlgorithmSigningSecretKey)
                .compact();
        token.setTokenValue(jwtTokenString);
        token.setExpiryAt(expiryDateAfter30Days);
        // Todo Create a UserSession table for store more details for this created token
        // Info like Session is active on MacBook Pro -> Chrome -> userId ->Token
        // save token in db
        return tokenRepository.save(token);
    }

    @Override
    public User validateToken(String tokenValue) throws  TokenInvalidException{

        JwtParser jwtParser = Jwts.parser()
                .verifyWith(jwths256macAlgorithmSigningSecretKey).build();

        // If token is invalid or tampered the jwt parsing exceptions are capture in controller advices
        Claims parsedClaims = jwtParser.parseSignedClaims(tokenValue).getPayload();

        Long expiryDate =  (Long) parsedClaims.get(Claims.EXPIRATION);
        Long currentDate = Calendar.getInstance().getTime().getTime();

        if(expiryDate < currentDate) {
            // Token is invalid
            throw new TokenInvalidException("Invalid JWT Token. Token has been expired.");
        }

        String userId = (String) parsedClaims.get("userId");
        Optional<User> optionalUser = userRepository.findById(Long.valueOf(userId));

        return optionalUser.orElse(null);
    }

    @Override
    public Boolean logout(String tokenValue) throws TokenInvalidException{
        Optional<Token> optionalToken = tokenRepository.findTokenByTokenValue(tokenValue);
        if(optionalToken.isEmpty()) throw new TokenInvalidException("Invalid token passed, user must be logged out already, please redirect to default or login page.");
        Token token = optionalToken.get();
        token.setState(State.INACTIVE);
        // setting expiry to one day before
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -1);
        System.out.println(calendar.getTime());
        token.setExpiryAt(calendar.getTime());
        tokenRepository.save(token);
        return true;
    }
}
