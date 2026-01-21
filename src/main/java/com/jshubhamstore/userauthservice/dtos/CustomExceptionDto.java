package com.jshubhamstore.userauthservice.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomExceptionDto {
    private String message;
    // custom fields can be added to detail feedback on what exception is and how to resolve it
}
