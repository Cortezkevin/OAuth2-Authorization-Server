package com.spring.security.oauth2_impl.authorization_server.repository;

import com.spring.security.oauth2_impl.authorization_server.model.Consent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConsentRepository extends JpaRepository<Consent, String> {
    Optional<Consent> findByClientIdAndPrincipal(String clientId, String principal);
    void deleteByClientIdAndPrincipal(String clientId, String principal);
}
