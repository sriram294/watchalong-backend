package com.example.movietracker.service;

import com.example.movietracker.model.User;
import com.example.movietracker.repository.UserRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    public CustomOidcUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) {
        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getEmail();
        Optional<User> found = userRepository.findByEmail(email);
        if (found.isEmpty()) {
            User u = new User();
            u.setEmail(email);
            u.setName(oidcUser.getFullName());
            userRepository.save(u);
        } else {
            User u = found.get();
            u.setName(oidcUser.getFullName());
            userRepository.save(u);
        }

        return oidcUser;
    }
}
