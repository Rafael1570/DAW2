package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.controllers;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserFormDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.security.Principal;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private static final Locale SPANISH = Locale.of("es");

    @Mock
    private UserService userService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private UserController controller;

    @Test
    @DisplayName("El listado carga la página de usuarios en el modelo")
    void listLoadsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        var page = new PageImpl<>(List.of(new UserDTO(1L, "admin@app.local", true, null, List.of("Administrador"))),
                pageable, 1);
        when(userService.list(pageable)).thenReturn(page);
        Model model = new ExtendedModelMap();

        String view = controller.list(pageable, model, SPANISH);

        assertEquals(UserController.LIST_VIEW, view);
        assertEquals(page, model.getAttribute("page"));
    }

    @Test
    @DisplayName("Crear un usuario válido redirige al listado con mensaje de éxito")
    void saveCreatesUser() {
        UserFormDTO form = validForm();
        BindingResult result = new BeanPropertyBindingResult(form, "user");
        var flash = new RedirectAttributesModelMap();
        when(messageSource.getMessage("msg.user-controller.insert.success", null, SPANISH)).thenReturn("ok");

        String view = controller.save(form, result, new ExtendedModelMap(), flash, SPANISH);

        assertEquals(UserController.LIST_REDIRECT, view);
        verify(userService).create(form);
        assertEquals("ok", flash.getFlashAttributes().get("successMessage"));
    }

    @Test
    @DisplayName("Con errores de validación se vuelve al formulario sin llamar al servicio")
    void saveWithValidationErrorsReturnsForm() {
        UserFormDTO form = validForm();
        BindingResult result = new BeanPropertyBindingResult(form, "user");
        result.rejectValue("email", "msg.required");

        String view = controller.save(form, result, new ExtendedModelMap(), new RedirectAttributesModelMap(), SPANISH);

        assertEquals(UserController.FORM_VIEW, view);
        verify(userService, never()).create(any());
    }

    @Test
    @DisplayName("Un email duplicado se marca como error del campo email")
    void saveDuplicateEmailMarksField() {
        UserFormDTO form = validForm();
        BindingResult result = new BeanPropertyBindingResult(form, "user");
        doThrow(new DuplicateResourceException("user", "email", form.getEmail())).when(userService).create(form);

        String view = controller.save(form, result, new ExtendedModelMap(), new RedirectAttributesModelMap(), SPANISH);

        assertEquals(UserController.FORM_VIEW, view);
        assertTrue(result.hasFieldErrors("email"));
    }

    @Test
    @DisplayName("Editar un usuario inexistente redirige con mensaje de error")
    void editMissingUserRedirects() {
        when(userService.getForEdit(99L)).thenThrow(new ResourceNotFoundException("user", "id", 99L));
        when(messageSource.getMessage("msg.user-controller.notfound", null, SPANISH)).thenReturn("no existe");
        var flash = new RedirectAttributesModelMap();

        String view = controller.editForm(99L, new ExtendedModelMap(), flash, SPANISH);

        assertEquals(UserController.LIST_REDIRECT, view);
        assertEquals("no existe", flash.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("Un administrador no puede borrarse a sí mismo")
    void deleteSelfShowsError() {
        Principal admin = () -> "admin@app.local";
        doThrow(new IllegalStateException()).when(userService).delete(1L, "admin@app.local");
        when(messageSource.getMessage("msg.user-controller.delete.self", null, SPANISH)).thenReturn("no");
        var flash = new RedirectAttributesModelMap();

        String view = controller.delete(1L, admin, flash, SPANISH);

        assertEquals(UserController.LIST_REDIRECT, view);
        assertEquals("no", flash.getFlashAttributes().get("errorMessage"));
    }

    private static UserFormDTO validForm() {
        UserFormDTO form = new UserFormDTO();
        form.setEmail("nuevo@app.local");
        form.setPassword("secreto");
        form.getRoleIds().add(1L);
        return form;
    }
}
