package com.jshubhamstore.userauthservice.advices;

import com.jshubhamstore.userauthservice.dtos.CustomExceptionDto;
import com.jshubhamstore.userauthservice.exceptions.PasswordMismatchException;
import com.jshubhamstore.userauthservice.exceptions.TokenInvalidException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class UserAuthServiceExceptionHandler {
    @ExceptionHandler(PasswordMismatchException.class)
    public ResponseEntity<CustomExceptionDto> handlePasswordMismatchException(PasswordMismatchException exception) {
        CustomExceptionDto exceptionDto = new CustomExceptionDto();
        exceptionDto.setMessage(exception.getMessage());
        return new ResponseEntity<>(exceptionDto,
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(TokenInvalidException.class)
    public ResponseEntity<CustomExceptionDto> handleTokenInvalidException(TokenInvalidException exception) {
        CustomExceptionDto exceptionDto = new CustomExceptionDto();
        exceptionDto.setMessage(exception.getMessage());
        return new ResponseEntity<>(exceptionDto,
                HttpStatus.UNAUTHORIZED);
    }

}
