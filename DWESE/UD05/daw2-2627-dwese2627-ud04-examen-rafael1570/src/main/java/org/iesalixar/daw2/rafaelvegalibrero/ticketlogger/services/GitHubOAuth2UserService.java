package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.Role;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.User;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class GitHubOAuth2UserService extends DefaultOAuth2UserService {

    public static final String ACCOUNT_NOT_LINKED = "github_account_not_linked";

    private final UserRepository userRepository;

    public GitHubOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) {
        if (!"github".equals(request.getClientRegistration().getRegistrationId())) {
            throw new OAuth2AuthenticationException("unsupported_provider");
        }

        OAuth2User githubUser = super.loadUser(request);
        Object id = githubUser.getAttribute("id");
        if (!(id instanceof Integer || id instanceof Long)) {
            throw new OAuth2AuthenticationException("invalid_github_identity");
        }
        long githubId = ((Number) id).longValue();
        if (githubId <= 0) {
            throw new OAuth2AuthenticationException("invalid_github_identity");
        }

        User user = userRepository.findByGithubId(githubId)
                .filter(User::isActive)
                .orElseThrow(() -> new OAuth2AuthenticationException(ACCOUNT_NOT_LINKED));

        var authorities = user.getRoles().stream()
                .map(Role::getName)
                .map(SimpleGrantedAuthority::new)
                .toList();

        // Principal.getName() devuelve el correo local, igual que con el login JDBC.
        return new DefaultOAuth2User(authorities, Map.of("email", user.getEmail()), "email");
    }
}
