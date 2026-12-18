package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.RegionCreateDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.RegionDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.RegionDetailDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.RegionUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RegionService {

    Page<RegionDTO> list(Pageable pageable);

    RegionUpdateDTO getForEdit(Long id);

    void create(RegionCreateDTO dto);

    void update(RegionUpdateDTO dto);

    void delete(Long id);

    RegionDetailDTO getDetail(Long id);
}
