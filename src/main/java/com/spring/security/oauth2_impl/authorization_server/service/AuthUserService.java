package com.spring.security.oauth2_impl.authorization_server.service;

import com.spring.security.oauth2_impl.authorization_server.dto.CreateUserDTO;
import com.spring.security.oauth2_impl.authorization_server.dto.ResponseDTO;
import com.spring.security.oauth2_impl.authorization_server.enums.RolName;
import com.spring.security.oauth2_impl.authorization_server.model.AuthUser;
import com.spring.security.oauth2_impl.authorization_server.model.Rol;
import com.spring.security.oauth2_impl.authorization_server.repository.AuthUserRepository;
import com.spring.security.oauth2_impl.authorization_server.repository.RolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthUserService {

    private final AuthUserRepository authUserRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public ResponseDTO<String> createUser(CreateUserDTO createUserDTO){
        Optional<AuthUser> authUserOptional = authUserRepository.findByUsername( createUserDTO.username() );
        if( authUserOptional.isPresent() ){
            return new ResponseDTO<>("This username is already in use.", "");
        }

        Set<Rol> roles = new HashSet<>();
        createUserDTO.roles().forEach( r -> {
            Rol rol = rolRepository.findByRol(RolName.valueOf( r ))
                    .orElseThrow(() -> new RuntimeException("Rol not found"));
            roles.add( rol );
        });

        AuthUser newUser = AuthUser.builder()
                .username( createUserDTO.username() )
                .password( passwordEncoder.encode( createUserDTO.password() ) )
                .roles( roles )
                .build();

        AuthUser userCreated = authUserRepository.save( newUser );
        return new ResponseDTO<>("User created", userCreated.getUsername());
    }
}
