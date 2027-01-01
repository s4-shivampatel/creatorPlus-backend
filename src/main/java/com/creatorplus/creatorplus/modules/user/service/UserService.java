
package com.creatorplus.creatorplus.modules.user.service;

import com.creatorplus.creatorplus.modules.user.entity.User;
import com.creatorplus.creatorplus.modules.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User findOrCreateUser(OidcUser oidcUser) {

        String email = oidcUser.getEmail();
        if (!Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            throw new IllegalArgumentException(
                    "Email is not verified"
            );
        }

        return userRepository.findByEmail(email)
                .orElseGet(() -> {

                    User user = new User();

                    user.setEmail(email);
                    user.setFullName(oidcUser.getFullName());
                    user.setProfilePicture(oidcUser.getPicture());
                    user.setEmailVerified(oidcUser.getEmailVerified());
                    user.setEnabled(true);

                    return userRepository.save(user);
                });
    }
}
