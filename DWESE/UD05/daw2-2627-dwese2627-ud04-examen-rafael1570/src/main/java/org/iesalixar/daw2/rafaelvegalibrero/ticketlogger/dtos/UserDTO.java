package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos;

import java.util.List;

/** Fila del listado de usuarios. */
public record UserDTO(Long id, String email, boolean active, Long githubId, List<String> roles) {
}
