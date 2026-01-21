package com.jshubhamstore.userauthservice.dtos;

import com.jshubhamstore.userauthservice.models.Role;
import com.jshubhamstore.userauthservice.models.User;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TokenValidationResponseDto {
    private boolean isTokenValid;
    private Long userId;
    private String email;
    private List<Role> assignedRoles;

    public static TokenValidationResponseDto from(User user) {
        TokenValidationResponseDto responseDto = new TokenValidationResponseDto();
        // as if the token is not valid we will throw an exception from userauthservice class
        responseDto.setTokenValid(true);
        responseDto.setUserId(user.getId());
        responseDto.setEmail(user.getEmail());
        responseDto.setAssignedRoles(user.getRoles());
        return responseDto;
    }
}
