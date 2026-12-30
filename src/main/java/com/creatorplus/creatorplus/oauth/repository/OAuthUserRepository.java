package com.creatorplus.creatorplus.oauth.repository;

import com.creatorplus.creatorplus.common.enums.OAuthProvider;
import com.creatorplus.creatorplus.oauth.entity.OAuthUserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OAuthUserRepository
        extends JpaRepository<OAuthUserAccount, Long> {

    Optional<OAuthUserAccount> findByProviderAndProviderUserId(
            OAuthProvider provider,
            String providerUserId
    );
}