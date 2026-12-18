package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.RoleDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserFormDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    Page<UserDTO> list(Pageable pageable);

    UserFormDTO getForEdit(Long id);

    void create(UserFormDTO form);

    void update(UserFormDTO form);

    void delete(Long id, String currentEmail);

    List<RoleDTO> roles();
}
