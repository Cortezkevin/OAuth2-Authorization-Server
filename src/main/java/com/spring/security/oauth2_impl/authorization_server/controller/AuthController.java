package com.spring.security.oauth2_impl.authorization_server.controller;

import com.spring.security.oauth2_impl.authorization_server.dto.CreateUserDTO;
import com.spring.security.oauth2_impl.authorization_server.dto.ResponseDTO;
import com.spring.security.oauth2_impl.authorization_server.service.AuthUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUserService authUserService;

    @PostMapping
    public ResponseEntity<ResponseDTO<String>> createUser(
            @RequestBody CreateUserDTO createUserDTO
            ){
        return ResponseEntity.status(HttpStatus.CREATED).body(authUserService.createUser( createUserDTO ));
    }
}
