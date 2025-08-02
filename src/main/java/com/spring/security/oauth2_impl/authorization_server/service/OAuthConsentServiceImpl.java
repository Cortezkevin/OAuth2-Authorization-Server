package com.spring.security.oauth2_impl.authorization_server.service;

import com.spring.security.oauth2_impl.authorization_server.model.Consent;
import com.spring.security.oauth2_impl.authorization_server.repository.ConsentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthConsentServiceImpl implements OAuth2AuthorizationConsentService {

    private final ConsentRepository consentRepository;

    @Override
    public void save(OAuth2AuthorizationConsent authorizationConsent) {
        consentRepository.save(
                Consent.builder().clientId(authorizationConsent.getRegisteredClientId())
                .principal(authorizationConsent.getPrincipalName())
                .authorities(authorizationConsent.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet()))
                .build()
        );
    }

    @Override
    public void remove(OAuth2AuthorizationConsent authorizationConsent) {
        consentRepository.deleteByClientIdAndPrincipal(authorizationConsent.getRegisteredClientId(), authorizationConsent.getPrincipalName());
    }

    @Override
    public OAuth2AuthorizationConsent findById(String registeredClientId, String principalName) {
        log.info("FindAuthConsentById -> {} - {}", registeredClientId, principalName );
        return consentRepository.findByClientIdAndPrincipal( registeredClientId, principalName )
                .map(Consent::toOAuth2AuthorizationConsent )
                .orElse(null);
                //.orElseThrow(() -> new RuntimeException("Consent not found -> " + registeredClientId + " - " + principalName));
    }
}
