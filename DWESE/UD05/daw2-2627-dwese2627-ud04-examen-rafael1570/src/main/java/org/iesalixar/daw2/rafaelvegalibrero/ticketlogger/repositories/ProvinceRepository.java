package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.Province;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio Spring Data para {@link Province}: sustituye al antiguo ProvinceDAO.
 * El {@link EntityGraph} carga la región en la misma consulta (equivale al JOIN FETCH).
 */
public interface ProvinceRepository extends JpaRepository<Province, Long> {

    @Override
    @EntityGraph(attributePaths = "region")
    Page<Province> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "region")
    Optional<Province> findWithRegionById(Long id);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
}
