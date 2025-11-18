package com.example.taskmanager.config;

import org.checkerframework.checker.units.qual.s;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CognitoGrantedAuthoritiesConverterTest {
    private final CognitoGrantedAuthoritiesConverter converter = new CognitoGrantedAuthoritiesConverter();

    @Test
    void convert_shouldMapGroupsAndRoles(){
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg","none")
                .claim("cognito:groups", List.of("admin"))
                .claim("roles", List.of("user"))
                .build();
        Collection<GrantedAuthority> authorities = converter.convert(jwt);
        assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_ADMIN","ROLE_USER");
    }

    @Test
    void convert_withMissingClaims_shouldReturnEmpty(){
        Jwt jwt = Jwt.withTokenValue("token").header("alg","none").claim("sub", "local-dev").build();
        System.out.println("jwt: " + jwt);
        assertThat(converter.convert(jwt)).isEmpty();
    }
}

