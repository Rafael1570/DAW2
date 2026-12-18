package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "github_id", unique = true)
    private Long githubId;

    @Column(name = "password_hash", nullable = false, length = 500)
    private String passwordHash;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "account_non_locked", nullable = false)
    private boolean accountNonLocked = true;

    @Column(name = "last_password_change")
    private LocalDateTime lastPasswordChange;

    @Column(name = "password_expires_at")
    private LocalDateTime passwordExpiresAt;

    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private UserProfile profile;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    /** Alta desde la administración de usuarios: la contraseña ya llega cifrada. */
    public User(String email, String encodedPassword, LocalDateTime changedAt, LocalDateTime expiresAt) {
        this.email = email;
        this.emailVerified = true;
        resetPassword(encodedPassword, changedAt, expiresAt);
    }

    /** Datos editables desde el CRUD de usuarios (solo ADMIN). */
    public void updateAccount(String email, boolean active, Long githubId, Set<Role> roles) {
        this.email = email;
        this.active = active;
        this.githubId = githubId;
        this.roles.clear();
        this.roles.addAll(roles);
    }

    public void resetPassword(String encodedPassword, LocalDateTime changedAt, LocalDateTime expiresAt) {
        passwordHash = encodedPassword;
        lastPasswordChange = changedAt;
        passwordExpiresAt = expiresAt;
        mustChangePassword = false;
        failedLoginAttempts = 0;
        accountNonLocked = true;
    }
}
