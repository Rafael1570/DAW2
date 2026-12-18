package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

/**
 * Formulario de alta y edición de usuarios. En la edición la contraseña es opcional:
 * si se deja vacía se conserva la actual.
 */
@Data
public class UserFormDTO {

    private Long id;

    @NotBlank(message = "{msg.required}")
    @Email
    @Size(max = 100)
    private String email;

    @Size(max = 72)
    private String password;

    private boolean active = true;

    @Positive
    private Long githubId;

    @NotEmpty(message = "{msg.user.roles.notempty}")
    private Set<Long> roleIds = new HashSet<>();
}
