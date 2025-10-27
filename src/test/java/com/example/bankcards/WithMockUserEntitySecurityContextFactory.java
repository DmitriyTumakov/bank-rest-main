package com.example.bankcards;

import com.example.bankcards.entity.UserEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

public class WithMockUserEntitySecurityContextFactory implements WithSecurityContextFactory<WithMockUserEntity> {
    @Override
    public SecurityContext createSecurityContext(WithMockUserEntity annotation) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        UserEntity principal = new UserEntity();
        principal.setId(annotation.id());
        principal.setUsername(annotation.username());

        Authentication auth = new UsernamePasswordAuthenticationToken(
                principal,
                "password",
                AuthorityUtils.createAuthorityList("ROLE_USER")
        );
        context.setAuthentication(auth);
        return context;
    }
}