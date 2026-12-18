package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.Region;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data para {@link Region}: sustituye al antiguo RegionDAO.
 * Las consultas se derivan del nombre de cada método.
 */
public interface RegionRepository extends JpaRepository<Region, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
}
