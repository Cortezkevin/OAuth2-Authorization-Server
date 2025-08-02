package com.spring.security.oauth2_impl.authorization_server.repository;

import com.spring.security.oauth2_impl.authorization_server.enums.RolName;
import com.spring.security.oauth2_impl.authorization_server.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, String> {
    Optional<Rol> findByRol(RolName rolName);
}
