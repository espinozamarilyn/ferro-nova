
package com.ferreteria.apiferreteria.dto.response;

import com.ferreteria.apiferreteria.generic.ResponseGeneric;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseUserLogin extends ResponseGeneric {

    private String accessToken;

    private String tokenType;

    private long expiresIn;

    private ResponseUserData user;
}
