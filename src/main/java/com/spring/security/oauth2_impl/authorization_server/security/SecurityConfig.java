package com.spring.security.oauth2_impl.authorization_server.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.spring.security.oauth2_impl.authorization_server.federated.FederatedIdentityAuthenticationEntryPoint;
import com.spring.security.oauth2_impl.authorization_server.federated.FederatedIdentityAuthenticationSuccessHandler;
import com.spring.security.oauth2_impl.authorization_server.federated.UserRepositoryOAuth2UserHandler;
import com.spring.security.oauth2_impl.authorization_server.service.ClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String CUSTOM_CONSENT_PAGE_URI = "/oauth2/consent";
    private static final String CUSTOM_LOGIN_PAGE_URI = "/login";

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ClientRegistrationRepository clientRegistrationRepository;

    private Consumer<OAuth2User> userRepositoryOAuthUserHandler() {
        return new UserRepositoryOAuth2UserHandler();
    }

    private AuthenticationSuccessHandler authenticationSuccessHandler() {
        FederatedIdentityAuthenticationSuccessHandler successHandler = new FederatedIdentityAuthenticationSuccessHandler();
        successHandler.setOauth2UserHandler( userRepositoryOAuthUserHandler());
        return successHandler;
    }

    private AuthenticationEntryPoint federatedIdentityAuthenticationEntryPoint(){
        return new FederatedIdentityAuthenticationEntryPoint( CUSTOM_LOGIN_PAGE_URI, clientRegistrationRepository );
    }

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults());
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity( http );
        http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
                .authorizationEndpoint(authEndpoint -> authEndpoint.consentPage( CUSTOM_CONSENT_PAGE_URI ).errorResponseHandler((request, response, exception) -> {
                    log.info("An error has occurred {}",exception.getMessage());
                }))
                .oidc(Customizer.withDefaults());
        http
                .exceptionHandling( exception -> exception.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                ))
                .oauth2ResourceServer(resourceServer -> resourceServer.jwt(Customizer.withDefaults()));

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults());
        http
                .authorizeHttpRequests( authorize -> authorize
                        .requestMatchers("/assets/**", CUSTOM_LOGIN_PAGE_URI).permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/client/**").permitAll()
                        .anyRequest().authenticated() )
                .formLogin(formLogin -> {
                    formLogin.loginPage(CUSTOM_LOGIN_PAGE_URI)
                            .permitAll()
                            .defaultSuccessUrl("/");
                })
                .exceptionHandling( exceptionHandling -> exceptionHandling.authenticationEntryPoint( federatedIdentityAuthenticationEntryPoint() ) )
                .oauth2Login(oauth2Login ->
                        oauth2Login
                                .loginPage(CUSTOM_LOGIN_PAGE_URI)
                                .successHandler(authenticationSuccessHandler())
                );
        http.csrf(c -> c.ignoringRequestMatchers("/api/auth/**", "/api/client/**"));
        return http.build();
    }

    @Bean
    public JWKSource<SecurityContext> jwkSource(){
        KeyPair keyPair = generateRSAKey();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(UUID.randomUUID().toString())
                .build();
        JWKSet jwkSet = new JWKSet(rsaKey);
        return new ImmutableJWKSet<>(jwkSet);
    }

    private KeyPair generateRSAKey() {
        KeyPair keyPair;
        try{
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            keyPair = keyPairGenerator.generateKeyPair();
        }catch (Exception e){
            throw new IllegalStateException(e);
        }
        return keyPair;
    }

    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource){
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings(){
        return AuthorizationServerSettings.builder()
                .issuer("http://localhost:5000")
                .build();
    }

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer(){
        return context -> {
            Authentication principal = context.getPrincipal();
            JwsHeader.Builder headers = context.getJwsHeader();
            JwtClaimsSet claims = context.getClaims().build();
            if(context.getTokenType().equals(OAuth2TokenType.ACCESS_TOKEN)){
                // Personalizar Token de Acceso -> access_token
                Set<String> roles = principal.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
                context.getClaims().claim("token_type", "access_token");
                context.getClaims().claim("roles", roles);
            }else if(context.getTokenType().equals(OidcParameterNames.ID_TOKEN)) {
                // Personalizar Token Oidc -> id_token
                context.getClaims().claim("token_type", "id_token");
            }
        };
    }
}
