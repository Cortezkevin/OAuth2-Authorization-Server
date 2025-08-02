package com.spring.security.oauth2_impl.authorization_server.model;

import com.spring.security.oauth2_impl.authorization_server.enums.RolName;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;

@Entity
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "roles")
public class Rol implements GrantedAuthority {

    @Id
    @GeneratedValue( strategy = GenerationType.UUID )
    private String id;

    @Enumerated(EnumType.STRING)
    private RolName rol;

    @Override
    public String getAuthority() {
        return rol.name();
    }
}
