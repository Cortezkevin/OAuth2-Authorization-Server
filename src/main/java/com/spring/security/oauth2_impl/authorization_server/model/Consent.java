package com.spring.security.oauth2_impl.authorization_server.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;

import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "`authorizationConsent`")
public class Consent {
    @Id
    @GeneratedValue( strategy = GenerationType.UUID)
    private String id;
    private String clientId;
    private String principal;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> authorities;

    public static OAuth2AuthorizationConsent toOAuth2AuthorizationConsent(Consent consent){
        return OAuth2AuthorizationConsent.withId(consent.clientId, consent.principal)
                .authorities( grantedAuthorities -> grantedAuthorities.addAll(consent.authorities.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet()))).build();
    }
}
