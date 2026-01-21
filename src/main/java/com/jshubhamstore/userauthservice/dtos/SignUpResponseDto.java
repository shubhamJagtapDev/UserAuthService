package com.jshubhamstore.userauthservice.dtos;

import com.jshubhamstore.userauthservice.models.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignUpResponseDto {
    private Long userId;
    private String email;
    public static SignUpResponseDto from(User user) {
        SignUpResponseDto responseDto = new SignUpResponseDto();
        responseDto.setEmail(user.getEmail());
        responseDto.setUserId(user.getId());
        return responseDto;
    }
}
