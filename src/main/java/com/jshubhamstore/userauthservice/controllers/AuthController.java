package com.jshubhamstore.userauthservice.controllers;

import com.jshubhamstore.userauthservice.dtos.*;
import com.jshubhamstore.userauthservice.exceptions.TokenInvalidException;
import com.jshubhamstore.userauthservice.models.Token;
import com.jshubhamstore.userauthservice.models.User;
import com.jshubhamstore.userauthservice.services.UserAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/users")
public class AuthController {
    private final UserAuthService userAuthService;

    @Autowired
    public AuthController(UserAuthService userAuthService) {
        this.userAuthService = userAuthService;
    }

    @PostMapping("/signup")
    public ResponseEntity<SignUpResponseDto> signUp(@RequestBody SignUpRequestDto requestDto) {
        User createdUser = userAuthService.signUp(requestDto.getName(), requestDto.getEmail(), requestDto.getPassword());
        return ResponseEntity.ok().body(SignUpResponseDto.from(createdUser));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDto> login(@RequestBody LoginRequestDto requestDto) {
        Token createdToken = userAuthService.login(requestDto.getEmail(), requestDto.getPassword());
        return ResponseEntity
                .ok(TokenDto.from(createdToken));
    }

    @PostMapping("/validate")
    public ResponseEntity<TokenValidationResponseDto> validateToken(@RequestBody TokenDto validateTokenDto) throws TokenInvalidException {
        System.out.println("validating token");
        User user = userAuthService.validateToken(validateTokenDto.getTokenValue());
        return ResponseEntity.ok(TokenValidationResponseDto.from(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Boolean> logOut(@RequestBody TokenDto request) throws TokenInvalidException {
        boolean isLogoutSuccessful = userAuthService.logout(request.getTokenValue());
        return ResponseEntity.ok(isLogoutSuccessful);
    }
}
