package com.manvastra.dto.auth;

import com.manvastra.dto.UserDto;
import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class AuthResponse {

    private UserDto user;
    private String token;
    private String refreshToken;
}