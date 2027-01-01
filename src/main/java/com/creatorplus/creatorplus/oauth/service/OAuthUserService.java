
package com.creatorplus.creatorplus.oauth.service;

import com.creatorplus.creatorplus.common.enums.OAuthProvider;
import com.creatorplus.creatorplus.modules.user.entity.User;
import com.creatorplus.creatorplus.modules.user.repository.UserRepository;
import com.creatorplus.creatorplus.modules.user.service.UserService;
import com.creatorplus.creatorplus.oauth.entity.OAuthUserAccount;
import com.creatorplus.creatorplus.oauth.repository.OAuthUserRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OAuthUserService {

    private final OAuthUserRepository oAuthUserRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Transactional
    public void registerOrUpdate(
            OAuthProvider provider,
            @NotNull OidcUser oidcUser
    ) {
        String providerSubject=oidcUser.getSubject();

        // 2. Check whether this OAuth account already exists
        OAuthUserAccount account =
                oAuthUserRepository
                        .findByProviderAndProviderUserId(
                                provider,
                                providerSubject
                        )
                        .orElseGet(OAuthUserAccount::new);

        // 3. Set or update account information
        account.setProvider(provider);
        account.setProviderUserId(oidcUser.getSubject());
        account.setEmail(oidcUser.getEmail());
        account.setEmailVerified(oidcUser.getEmailVerified());
        account.setFullName(oidcUser.getFullName());
        account.setProfilePicture(oidcUser.getPicture());

        // Associate internal user
        if (account.getId() == null || account.getUser() == null) {
            User user = userService.findOrCreateUser(oidcUser);
            account.setUser(user);
        }

         oAuthUserRepository.save(account);
    }



}
