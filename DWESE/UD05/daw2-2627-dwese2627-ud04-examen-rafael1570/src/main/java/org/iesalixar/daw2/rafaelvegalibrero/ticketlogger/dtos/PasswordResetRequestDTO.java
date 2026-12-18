package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordResetRequestDTO {

    @NotBlank
    @Email
    @Size(max = 100)
    private String email;
}
