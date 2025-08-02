package com.spring.security.oauth2_impl.authorization_server.service;

import com.spring.security.oauth2_impl.authorization_server.enums.RolName;
import com.spring.security.oauth2_impl.authorization_server.model.Rol;
import com.spring.security.oauth2_impl.authorization_server.repository.RolRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RolService {

    private final RolRepository rolRepository;

    @PostConstruct
    private void init(){
        Rol rolAdmin = Rol.builder().rol(RolName.ROLE_ADMIN).build();
        Rol rolUser = Rol.builder().rol(RolName.ROLE_USER).build();
        List<Rol> rolList = List.of( rolAdmin, rolUser );
        rolList.forEach( r -> {
            Optional<Rol> rolDB = rolRepository.findByRol( r.getRol() );
            if(rolDB.isEmpty()){
                rolRepository.save( r );
            }
        });
    }
}
