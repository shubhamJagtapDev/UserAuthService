package com.jshubhamstore.userauthservice.services;

import com.jshubhamstore.userauthservice.exceptions.PasswordMismatchException;
import com.jshubhamstore.userauthservice.exceptions.TokenInvalidException;
import com.jshubhamstore.userauthservice.models.State;
import com.jshubhamstore.userauthservice.models.Token;
import com.jshubhamstore.userauthservice.models.User;
import com.jshubhamstore.userauthservice.repositories.TokenRepository;
import com.jshubhamstore.userauthservice.repositories.UserRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.Optional;

@Service
public class UserAuthServiceImpl implements UserAuthService {
    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserAuthServiceImpl(UserRepository userRepository,
                               BCryptPasswordEncoder encoder, TokenRepository tokenRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = encoder;
        this.tokenRepository = tokenRepository;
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

        // random alphanumeric string with 128 length
        token.setTokenValue(RandomStringUtils.randomAlphanumeric(128));

        // setting the expiry date
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 30);
        Date expiryDateAfter30Days = calendar.getTime();
        token.setExpiryAt(expiryDateAfter30Days);
        token.setState(State.ACTIVE);

        // save token in db
        return tokenRepository.save(token);
    }

    @Override
    public User validateToken(String tokenValue) throws  TokenInvalidException{
        Optional<Token> optionalToken = tokenRepository.findTokenByTokenValueAndExpiryAtGreaterThanEqual(tokenValue, new Date());
        if(optionalToken.isEmpty()) {
            // invalid token
            throw new TokenInvalidException("Token Validation failed, invalid token passed");
        }

        return optionalToken.get().getUser();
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
