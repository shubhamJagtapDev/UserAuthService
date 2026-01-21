package com.jshubhamstore.userauthservice.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Entity(name = "user_tokens")
public class Token extends BaseModel{
    private String tokenValue;
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;
    private Date expiryAt;
    @Enumerated(EnumType.ORDINAL)
    private State state;
}
/*
 * we need not return the whole token object, instead just return tokenValue
 */

/*
 1         1
Token --- User -> M:1
 M         1
* */