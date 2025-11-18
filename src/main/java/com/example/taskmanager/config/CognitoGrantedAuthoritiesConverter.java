package com.example.taskmanager.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CognitoGrantedAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    @Override public Collection<GrantedAuthority> convert(Jwt jwt){
        List<GrantedAuthority> authorities = new ArrayList<>();
        Object groups = jwt.getClaims().get("cognito:groups"); if(groups instanceof List){ ((List<?>)groups).forEach(g->authorities.add(new SimpleGrantedAuthority("ROLE_"+g.toString().toUpperCase()))); }
        Object roles = jwt.getClaims().get("roles"); if(roles instanceof List){ ((List<?>)roles).forEach(r->authorities.add(new SimpleGrantedAuthority("ROLE_"+r.toString().toUpperCase()))); }
        return authorities;
    }
}
