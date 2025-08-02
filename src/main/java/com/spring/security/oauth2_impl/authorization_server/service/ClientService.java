package com.spring.security.oauth2_impl.authorization_server.service;

import com.spring.security.oauth2_impl.authorization_server.dto.CreateClientDTO;
import com.spring.security.oauth2_impl.authorization_server.dto.ResponseDTO;
import com.spring.security.oauth2_impl.authorization_server.model.Client;
import com.spring.security.oauth2_impl.authorization_server.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClientService implements RegisteredClientRepository{

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void save(RegisteredClient registeredClient) {

    }

    public ResponseDTO<String> create(CreateClientDTO dto){
        Client client = clientFrom(dto);
        clientRepository.save(client);
        return new ResponseDTO<>("Client Created", client.getClientName());
    }

    @Override
    public RegisteredClient findById(String id) {
        log.info("FindById -> {}", id);
        return clientRepository.findById( id )
                .map( Client::toRegisteredClient )
                .orElseThrow(() -> new RuntimeException("Id not found"));
    }

    @Override
    public RegisteredClient findByClientId(String clientId) {
        log.info("FindByClientId -> {}", clientId);
        return clientRepository.findByClientId( clientId )
                .map( Client::toRegisteredClient )
                .orElseThrow(() -> new RuntimeException("Client Id not found"));
    }

    private Client clientFrom(CreateClientDTO dto){
        return Client.builder()
                .clientId(dto.clientId())
                .clientName(dto.clientName())
                .clientSecret(passwordEncoder.encode( dto.clientSecret() ))
                .authenticationMethods(dto.authenticationMethods())
                .redirectUris(dto.redirectUris())
                .scopes(dto.scopes())
                .authorizationGrantTypes(dto.authorizationGrantTypes())
                .requireProofKey(dto.requireProofKey())
                .requireAuthorizationConsent(dto.requireAuthorizationConsent())
                .build();
    }
}
