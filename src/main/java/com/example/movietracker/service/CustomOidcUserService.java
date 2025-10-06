package com.example.movietracker.service;

import com.example.movietracker.model.User;
import com.example.movietracker.repository.UserRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@Service
public class CustomOidcUserService extends OidcUserService {
    private static final Logger logger = LoggerFactory.getLogger(CustomOidcUserService.class);

    private final UserRepository userRepository;

    public CustomOidcUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) {
        logger.info("Loading OIDC user");
        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getEmail();
        Optional<User> found = userRepository.findByEmail(email);
        if (found.isEmpty()) {
            logger.info("Creating new user with email: {}", email);
            User u = new User();
            u.setEmail(email);
            u.setName(oidcUser.getFullName());
            userRepository.save(u);
        } else {
            logger.info("Updating user with email: {}", email);
            User u = found.get();
            u.setName(oidcUser.getFullName());
            userRepository.save(u);
        }

        return oidcUser;
    }
}
