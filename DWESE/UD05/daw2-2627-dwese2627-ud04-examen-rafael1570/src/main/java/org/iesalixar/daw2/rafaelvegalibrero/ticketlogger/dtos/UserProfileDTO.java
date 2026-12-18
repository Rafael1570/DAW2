package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {

    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Size(max = 30)
    private String phoneNumber;

    @Size(max = 500)
    private String bio;

    @Pattern(regexp = "(?:es|en)?", message = "{msg.profile.locale.invalid}")
    private String locale;
}
