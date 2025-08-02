package com.spring.security.oauth2_impl.authorization_server.controller;

import com.spring.security.oauth2_impl.authorization_server.dto.CreateClientDTO;
import com.spring.security.oauth2_impl.authorization_server.dto.ResponseDTO;
import com.spring.security.oauth2_impl.authorization_server.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping("/create")
    public ResponseEntity<ResponseDTO<String>> create(
            @RequestBody CreateClientDTO dto
            ){
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.create(dto));
    }
}
