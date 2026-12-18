package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos;

/** Rol mostrado en el listado de roles y en el selector del formulario de usuario. */
public record RoleDTO(Long id, String name, String displayName, String description, int userCount) {
}
