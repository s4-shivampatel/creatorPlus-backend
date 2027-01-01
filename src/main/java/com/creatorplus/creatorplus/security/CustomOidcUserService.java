package com.creatorplus.creatorplus.security;

import com.creatorplus.creatorplus.common.enums.OAuthProvider;
import com.creatorplus.creatorplus.modules.user.service.UserService;
import com.creatorplus.creatorplus.oauth.service.OAuthUserService;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.client.web.OAuth2LoginAuthenticationFilter;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomOidcUserService implements OAuth2UserService<OidcUserRequest , OidcUser>  {


    private final OAuthUserService oAuthUserService;
    private final UserService userService;
    private final OidcUserService oidcUserService=new OidcUserService();

    @Override
    public @Nullable OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {

        //fetching oidc user from request
        OidcUser oidcUser= oidcUserService.loadUser(userRequest);

        //provider name
        OAuthProvider provider = OAuthProvider.valueOf(
                userRequest.getClientRegistration()
                        .getRegistrationId()
                        .toUpperCase()
        );
        //OAuth Account
        oAuthUserService.registerOrUpdate(provider,oidcUser);
        return oidcUser;
    }
}
