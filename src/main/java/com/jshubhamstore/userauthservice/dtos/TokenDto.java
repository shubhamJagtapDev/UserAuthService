package com.jshubhamstore.userauthservice.dtos;

import com.jshubhamstore.userauthservice.models.Token;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class TokenDto {
    private String tokenValue;
    private Date expiryAt;
    private String email;

    public static TokenDto from(Token token) {
        TokenDto tokenDto = new TokenDto();
        tokenDto.setTokenValue(token.getTokenValue());
        tokenDto.setExpiryAt(token.getExpiryAt());
        tokenDto.setEmail(token.getUser().getEmail());
        return tokenDto;
    }
}
