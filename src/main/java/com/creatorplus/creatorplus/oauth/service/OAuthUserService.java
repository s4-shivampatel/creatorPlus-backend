
package com.creatorplus.creatorplus.oauth.service;

import com.creatorplus.creatorplus.common.enums.OAuthProvider;
import com.creatorplus.creatorplus.oauth.entity.OAuthUserAccount;
import com.creatorplus.creatorplus.oauth.repository.OAuthUserRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OAuthUserService {
    @Autowired
    private final OAuthUserRepository oAuthUserRepository;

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
        account.setProvider(OAuthProvider.GOOGLE);
        account.setProviderUserId(oidcUser.getSubject());
        account.setEmail(oidcUser.getEmail());
        account.setEmailVerified(oidcUser.getEmailVerified());
        account.setFullName(oidcUser.getFullName());
        account.setProfilePicture(oidcUser.getPicture());


         oAuthUserRepository.save(account);
    }
}
