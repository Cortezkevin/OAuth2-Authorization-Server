package com.spring.security.oauth2_impl.authorization_server.dto;

public record ResponseDTO<T>(
        String message,
        T content
) {
}
