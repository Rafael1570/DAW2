package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByUserEmail(String email);
}
