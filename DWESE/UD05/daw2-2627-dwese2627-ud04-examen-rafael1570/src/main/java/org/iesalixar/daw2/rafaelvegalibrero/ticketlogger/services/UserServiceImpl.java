package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.RoleDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserFormDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.Role;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.User;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories.RoleRepository;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Gestión de usuarios y asignación de roles (funcionalidad fusionada del proyecto User-Roles),
 * implementada sobre repositorios Spring Data.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final int PASSWORD_VALIDITY_MONTHS = 3;
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> list(Pageable pageable) {
        return userRepository.findAll(SortWhitelist.apply(pageable, "id", "email", "active"))
                .map(user -> new UserDTO(user.getId(), user.getEmail(), user.isActive(), user.getGithubId(),
                        user.getRoles().stream().map(Role::getDisplayName).sorted().toList()));
    }

    @Override
    @Transactional(readOnly = true)
    public UserFormDTO getForEdit(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user", "id", id));
        UserFormDTO form = new UserFormDTO();
        form.setId(user.getId());
        form.setEmail(user.getEmail());
        form.setActive(user.isActive());
        form.setGithubId(user.getGithubId());
        user.getRoles().forEach(role -> form.getRoleIds().add(role.getId()));
        return form;
    }

    @Override
    public void create(UserFormDTO form) {
        String email = normalize(form.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("user", "email", email);
        }
        checkGithubId(form.getGithubId(), null);
        String password = requirePassword(form.getPassword());
        LocalDateTime now = LocalDateTime.now();
        User user = new User(email, passwordEncoder.encode(password), now, now.plusMonths(PASSWORD_VALIDITY_MONTHS));
        user.updateAccount(email, form.isActive(), form.getGithubId(), findRoles(form.getRoleIds()));
        userRepository.save(user);
    }

    @Override
    public void update(UserFormDTO form) {
        User user = userRepository.findForUpdateById(form.getId())
                .orElseThrow(() -> new ResourceNotFoundException("user", "id", form.getId()));
        String email = normalize(form.getEmail());
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, user.getId())) {
            throw new DuplicateResourceException("user", "email", email);
        }
        checkGithubId(form.getGithubId(), user.getId());
        user.updateAccount(email, form.isActive(), form.getGithubId(), findRoles(form.getRoleIds()));
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            LocalDateTime now = LocalDateTime.now();
            user.resetPassword(passwordEncoder.encode(requirePassword(form.getPassword())),
                    now, now.plusMonths(PASSWORD_VALIDITY_MONTHS));
        }
    }

    @Override
    public void delete(Long id, String currentEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user", "id", id));
        if (user.getEmail().equalsIgnoreCase(currentEmail)) {
            // Un administrador no puede borrar su propia cuenta y quedarse fuera de la aplicación.
            throw new IllegalStateException("No puedes eliminar tu propio usuario");
        }
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> roles() {
        return roleRepository.findAll().stream()
                .map(role -> new RoleDTO(role.getId(), role.getName(), role.getDisplayName(),
                        role.getDescription(), role.getUsers().size()))
                .toList();
    }

    private Set<Role> findRoles(Set<Long> ids) {
        List<Role> roles = roleRepository.findAllById(ids);
        if (ids.isEmpty() || roles.size() != ids.size()) {
            throw new IllegalArgumentException("roleIds");
        }
        return new HashSet<>(roles);
    }

    private void checkGithubId(Long githubId, Long userId) {
        if (githubId == null) {
            return;
        }
        userRepository.findByGithubId(githubId)
                .filter(other -> !Objects.equals(other.getId(), userId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("user", "githubId", githubId);
                });
    }

    private static String requirePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("password");
        }
        return password;
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
