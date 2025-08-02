package com.spring.security.oauth2_impl.authorization_server.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

import java.util.Date;
import java.util.Set;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "client")
public class Client {

    @Id
    @GeneratedValue( strategy = GenerationType.UUID )
    private String id;
    private String clientId;
    private String clientSecret;
    private String clientName;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<ClientAuthenticationMethod> authenticationMethods;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<AuthorizationGrantType> authorizationGrantTypes;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> redirectUris;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> scopes;

    private boolean requireProofKey;
    private boolean requireAuthorizationConsent;

    public static RegisteredClient toRegisteredClient(Client client){
        RegisteredClient.Builder builder = RegisteredClient.withId(client.getClientId())
                .clientId(client.getClientId())
                .clientSecret(client.getClientSecret())
                .clientIdIssuedAt(new Date().toInstant())
                .clientAuthenticationMethods( am -> am.addAll( client.getAuthenticationMethods() ))
                .authorizationGrantTypes( ag -> ag.addAll( client.getAuthorizationGrantTypes() ))
                .redirectUris( ru -> ru.addAll( client.getRedirectUris() ))
                .scopes( sc -> sc.addAll( client.getScopes() ) )
                .clientSettings( ClientSettings.builder().requireProofKey( client.isRequireProofKey() ).requireAuthorizationConsent(client.isRequireAuthorizationConsent()).build() );
        return builder.build();
    }
}
