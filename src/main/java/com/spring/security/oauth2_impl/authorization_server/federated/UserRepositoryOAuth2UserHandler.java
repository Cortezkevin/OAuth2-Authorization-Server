package com.spring.security.oauth2_impl.authorization_server.federated;

import java.util.function.Consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Slf4j
public final class UserRepositoryOAuth2UserHandler implements Consumer<OAuth2User> {

    @Override
    public void accept(OAuth2User user) {
        log.info("ACCEPT GOOGLE USER {}" , user.toString());
    }

}