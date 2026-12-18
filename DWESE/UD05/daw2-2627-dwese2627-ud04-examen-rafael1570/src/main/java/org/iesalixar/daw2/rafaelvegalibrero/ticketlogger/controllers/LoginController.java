package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.handlers.CustomOAuth2FailureHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final ObjectProvider<ClientRegistrationRepository> registrations;
    private final boolean memoryLogin;

    public LoginController(ObjectProvider<ClientRegistrationRepository> registrations, Environment environment) {
        this.registrations = registrations;
        this.memoryLogin = environment.matchesProfiles("memory");
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request, Model model) {
        ClientRegistrationRepository clients = registrations.getIfAvailable();
        model.addAttribute("githubLoginEnabled", clients != null && clients.findByRegistrationId("github") != null);
        model.addAttribute("memoryLogin", memoryLogin);

        HttpSession session = request.getSession(false);
        if (session != null) {
            model.addAttribute("githubLoginError", session.getAttribute(CustomOAuth2FailureHandler.ERROR_ATTRIBUTE));
            session.removeAttribute(CustomOAuth2FailureHandler.ERROR_ATTRIBUTE);
        }
        return "views/login/login";
    }
}
