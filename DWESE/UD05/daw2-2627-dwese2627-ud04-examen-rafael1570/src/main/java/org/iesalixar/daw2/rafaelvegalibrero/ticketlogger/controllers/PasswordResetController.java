package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.PasswordResetDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.PasswordResetRequestDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.InvalidPasswordResetTokenException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services.PasswordResetService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
public class PasswordResetController {

    private static final String FORGOT_FORM = "views/reset-password/forgot-password";
    private static final String RESET_FORM = "views/reset-password/reset-password";
    private static final String FORGOT_REDIRECT = "redirect:/auth/forgot-password";

    private final PasswordResetService resetService;
    private final String resetPath;

    public PasswordResetController(PasswordResetService resetService, @Value("${app.password-reset.path}") String resetPath) {
        this.resetService = resetService;
        this.resetPath = resetPath;
    }

    @GetMapping("/auth/forgot-password")
    public String showForgotPasswordForm(Model model) {
        model.addAttribute("dto", new PasswordResetRequestDTO());
        return FORGOT_FORM;
    }

    @PostMapping("/auth/forgot")
    public String handleForgotPassword(@Valid @ModelAttribute("dto") PasswordResetRequestDTO dto,
                                       BindingResult result, HttpServletRequest request,
                                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FORGOT_FORM;
        }

        resetService.requestPasswordReset(dto.getEmail(), request.getRemoteAddr(), request.getHeader("User-Agent"));
        redirectAttributes.addFlashAttribute("resetRequested", true);
        return FORGOT_REDIRECT;
    }

    @GetMapping("${app.password-reset.path}")
    public String showResetPasswordForm(@RequestParam(required = false) String token, Model model,
                                        HttpServletResponse response, RedirectAttributes redirectAttributes) {
        response.setHeader("Referrer-Policy", "no-referrer");
        if (!resetService.isValidToken(token)) {
            return invalidToken(redirectAttributes);
        }

        PasswordResetDTO dto = new PasswordResetDTO();
        dto.setToken(token);
        model.addAttribute("dto", dto);
        model.addAttribute("resetPath", resetPath);
        return RESET_FORM;
    }

    @PostMapping("${app.password-reset.path}")
    public String handleResetPassword(@Valid @ModelAttribute("dto") PasswordResetDTO dto,
                                      BindingResult result, Model model, HttpServletResponse response,
                                      RedirectAttributes redirectAttributes) {
        response.setHeader("Referrer-Policy", "no-referrer");

        if (!result.hasFieldErrors("newPassword")
                && dto.getNewPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            result.rejectValue("newPassword", "password.reset.too-long");
        }
        if (!result.hasFieldErrors("confirmPassword") && !result.hasFieldErrors("newPassword")
                && !dto.getNewPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch");
        }

        if (result.hasErrors()) {
            if (!resetService.isValidToken(dto.getToken())) {
                return invalidToken(redirectAttributes);
            }
            model.addAttribute("resetPath", resetPath);
            return RESET_FORM;
        }

        try {
            resetService.resetPassword(dto.getToken(), dto.getNewPassword());
        } catch (InvalidPasswordResetTokenException exception) {
            return invalidToken(redirectAttributes);
        }

        redirectAttributes.addFlashAttribute("passwordReset", true);
        return "redirect:/login";
    }

    private String invalidToken(RedirectAttributes attributes) {
        attributes.addFlashAttribute("invalidResetToken", true);
        return FORGOT_REDIRECT;
    }
}
