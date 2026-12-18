package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.handlers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services.GitHubOAuth2UserService;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.LocaleResolver;

import java.io.IOException;
import java.util.Locale;

@Component
public class CustomOAuth2FailureHandler implements AuthenticationFailureHandler {

    public static final String ERROR_ATTRIBUTE = "githubLoginError";

    private final DefaultRedirectStrategy redirectStrategy = new DefaultRedirectStrategy();
    private final LocaleResolver localeResolver;

    public CustomOAuth2FailureHandler(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        Locale locale = localeResolver.resolveLocale(request);
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        String messageKey = "spring.security.ui.login.github.error";
        if (exception instanceof OAuth2AuthenticationException oauth2Exception
                && GitHubOAuth2UserService.ACCOUNT_NOT_LINKED.equals(oauth2Exception.getError().getErrorCode())) {
            messageKey = "spring.security.ui.login.github.not-linked";
        }

        localeResolver.setLocale(request, response, locale);
        request.getSession().setAttribute(ERROR_ATTRIBUTE, messageKey);
        redirectStrategy.sendRedirect(request, response, "/login");
    }
}
