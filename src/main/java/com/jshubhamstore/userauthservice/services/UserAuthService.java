package com.jshubhamstore.userauthservice.services;

import com.jshubhamstore.userauthservice.exceptions.PasswordMismatchException;
import com.jshubhamstore.userauthservice.exceptions.TokenInvalidException;
import com.jshubhamstore.userauthservice.models.Token;
import com.jshubhamstore.userauthservice.models.User;

public interface UserAuthService {
    User signUp(String name, String email, String rawPassword);
    Token login(String email, String rawPassword) throws PasswordMismatchException;
    User validateToken(String tokenValue) throws TokenInvalidException;
    Boolean logout(String tokenValue) throws TokenInvalidException;
}
