package com.spring.security.oauth2_impl.authorization_server.dto;

import java.util.List;

public record CreateUserDTO(
        String username,
        String password,
        List<String> roles
) {
}
