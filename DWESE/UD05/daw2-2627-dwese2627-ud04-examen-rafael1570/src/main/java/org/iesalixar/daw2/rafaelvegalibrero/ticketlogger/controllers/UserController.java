package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserFormDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Locale;

/**
 * CRUD de usuarios con asignación de roles (fusionado del proyecto User-Roles).
 * Solo accesible para ADMIN: lo exige SecurityConfig y también {@link PreAuthorize}.
 */
@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    static final String LIST_VIEW = "views/user/user-list";
    static final String FORM_VIEW = "views/user/user-form";
    static final String LIST_REDIRECT = "redirect:/users";

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final MessageSource messageSource;

    public UserController(UserService userService, MessageSource messageSource) {
        this.userService = userService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String list(@PageableDefault(size = 10, sort = "email") Pageable pageable, Model model, Locale locale) {
        try {
            Page<UserDTO> page = userService.list(pageable);
            model.addAttribute("page", page);
            Sort.Order order = page.getSort().stream().findFirst().orElse(Sort.Order.asc("email"));
            model.addAttribute("sortParam", order.getProperty() + "," + order.getDirection().name().toLowerCase());
        } catch (IllegalArgumentException ex) {
            logger.warn("Ordenación no válida en el listado de usuarios: {}", ex.getMessage());
            model.addAttribute("page", Page.empty(pageable));
            model.addAttribute("sortParam", "email,asc");
            model.addAttribute("errorMessage", messageSource.getMessage("msg.user-controller.sort.invalid", null, locale));
        }
        return LIST_VIEW;
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("user", new UserFormDTO());
        return form(model);
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam Long id, Model model, RedirectAttributes flash, Locale locale) {
        try {
            model.addAttribute("user", userService.getForEdit(id));
            return form(model);
        } catch (ResourceNotFoundException ex) {
            flash.addFlashAttribute("errorMessage", messageSource.getMessage("msg.user-controller.notfound", null, locale));
            return LIST_REDIRECT;
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("user") UserFormDTO user, BindingResult result, Model model,
                       RedirectAttributes flash, Locale locale) {
        if (result.hasErrors()) {
            return form(model);
        }
        boolean creating = user.getId() == null;
        try {
            if (creating) {
                userService.create(user);
            } else {
                userService.update(user);
            }
        } catch (DuplicateResourceException ex) {
            result.rejectValue("githubId".equals(ex.getField()) ? "githubId" : "email", "msg.user.duplicate");
            return form(model);
        } catch (IllegalArgumentException ex) {
            boolean roles = "roleIds".equals(ex.getMessage());
            result.rejectValue(roles ? "roleIds" : "password", roles ? "msg.user.roles.notempty" : "msg.user.password.size");
            return form(model);
        } catch (ResourceNotFoundException ex) {
            flash.addFlashAttribute("errorMessage", messageSource.getMessage("msg.user-controller.notfound", null, locale));
            return LIST_REDIRECT;
        }
        String key = creating ? "msg.user-controller.insert.success" : "msg.user-controller.update.success";
        flash.addFlashAttribute("successMessage", messageSource.getMessage(key, null, locale));
        return LIST_REDIRECT;
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, Principal principal, RedirectAttributes flash, Locale locale) {
        try {
            userService.delete(id, principal.getName());
            flash.addFlashAttribute("successMessage",
                    messageSource.getMessage("msg.user-controller.delete.success", null, locale));
        } catch (ResourceNotFoundException ex) {
            flash.addFlashAttribute("errorMessage", messageSource.getMessage("msg.user-controller.notfound", null, locale));
        } catch (IllegalStateException ex) {
            flash.addFlashAttribute("errorMessage", messageSource.getMessage("msg.user-controller.delete.self", null, locale));
        }
        return LIST_REDIRECT;
    }

    private String form(Model model) {
        model.addAttribute("allRoles", userService.roles());
        return FORM_VIEW;
    }
}
