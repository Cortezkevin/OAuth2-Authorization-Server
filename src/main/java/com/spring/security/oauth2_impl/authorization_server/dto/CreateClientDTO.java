package com.spring.security.oauth2_impl.authorization_server.dto;

import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

import java.util.Set;

public record CreateClientDTO(
        String clientId,
        String clientSecret,
        String clientName,
        Set<ClientAuthenticationMethod> authenticationMethods,
        Set<AuthorizationGrantType> authorizationGrantTypes,
        Set<String> redirectUris,
        Set<String> scopes,
        boolean requireProofKey,
        boolean requireAuthorizationConsent
){
}
