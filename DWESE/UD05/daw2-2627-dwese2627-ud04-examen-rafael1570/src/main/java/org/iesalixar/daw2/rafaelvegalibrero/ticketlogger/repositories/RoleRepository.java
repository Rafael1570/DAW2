package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}
