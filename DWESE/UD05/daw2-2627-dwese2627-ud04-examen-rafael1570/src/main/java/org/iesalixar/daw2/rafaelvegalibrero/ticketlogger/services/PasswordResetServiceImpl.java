package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.PasswordResetToken;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.User;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.InvalidPasswordResetTokenException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories.PasswordResetTokenRepository;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordResetServiceImpl.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Pattern TOKEN_FORMAT = Pattern.compile("[A-Za-z0-9_-]{43}");
    private static final int TOKEN_TTL_MINUTES = 45;
    private static final int PASSWORD_EXPIRY_DAYS = 90;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final AppUrlService appUrlService;
    private final TaskExecutor executor;
    private final TransactionTemplate transactions;

    public PasswordResetServiceImpl(UserRepository userRepository, PasswordResetTokenRepository tokenRepository,
                                    PasswordEncoder passwordEncoder, MailService mailService,
                                    AppUrlService appUrlService,
                                    @Qualifier("passwordResetExecutor") TaskExecutor executor,
                                    TransactionTemplate transactions) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
        this.appUrlService = appUrlService;
        this.executor = executor;
        this.transactions = transactions;
    }

    @Override
    public void requestPasswordReset(String email, String requestIp, String userAgent) {
        Locale locale = LocaleContextHolder.getLocale();
        try {
            executor.execute(() -> issueTokenAndSendEmail(email, requestIp, userAgent, locale));
        } catch (TaskRejectedException exception) {
            logger.warn("La cola de recuperación de contraseñas no admite más solicitudes");
        }
    }

    private void issueTokenAndSendEmail(String email, String requestIp, String userAgent, Locale locale) {
        if (!mailService.isConfigured()) {
            return;
        }

        try {
            ResetNotice notice = transactions.execute(status -> userRepository.findForUpdateByEmailIgnoreCase(email)
                    .filter(User::isActive)
                    .map(user -> issueToken(user, requestIp, userAgent))
                    .orElse(null));
            if (notice != null) {
                String resetUrl = appUrlService.buildResetUrl(notice.rawToken(), locale);
                mailService.sendTemplate(notice.email(), "mail.passwordreset.subject", "mail/password-reset",
                        Map.of("resetUrl", resetUrl, "ttlMinutes", TOKEN_TTL_MINUTES), locale);
            }
        } catch (RuntimeException exception) {
            logger.warn("No se pudo tramitar una solicitud de recuperación ({})", exception.getClass().getSimpleName());
        }
    }

    private ResetNotice issueToken(User user, String requestIp, String userAgent) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        byte[] random = new byte[32];
        SECURE_RANDOM.nextBytes(random);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(random);

        tokenRepository.invalidateAllActiveTokensForUser(user.getId(), now);
        tokenRepository.save(new PasswordResetToken(user, hashToken(rawToken), now,
                now.plusMinutes(TOKEN_TTL_MINUTES), truncate(requestIp, 45), truncate(userAgent, 255)));
        return new ResetNotice(user.getEmail(), rawToken);
    }

    @Override
    public boolean isValidToken(String rawToken) {
        return rawToken != null && TOKEN_FORMAT.matcher(rawToken).matches()
                && tokenRepository.existsByTokenHashAndUsedAtIsNullAndExpiresAtAfterAndUserActiveTrue(
                        hashToken(rawToken), LocalDateTime.now(ZoneOffset.UTC));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || !TOKEN_FORMAT.matcher(rawToken).matches()) {
            throw new InvalidPasswordResetTokenException();
        }
        String tokenHash = hashToken(rawToken);

        // El bloqueo se toma con la versión confirmada más reciente de la cuenta.
        User user = tokenRepository.findUserIdByTokenHash(tokenHash)
                .flatMap(userRepository::findForUpdateById)
                .filter(User::isActive)
                .orElseThrow(InvalidPasswordResetTokenException::new);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (tokenRepository.consumeValidToken(tokenHash, now) != 1) {
            throw new InvalidPasswordResetTokenException();
        }

        user.resetPassword(passwordEncoder.encode(newPassword), now, now.plusDays(PASSWORD_EXPIRY_DAYS));
    }

    private static String hashToken(String rawToken) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 no está disponible", exception);
        }
    }

    private static String truncate(String text, int maxLength) {
        if (text == null || text.codePointCount(0, text.length()) <= maxLength) {
            return text;
        }
        return text.substring(0, text.offsetByCodePoints(0, maxLength));
    }

    private record ResetNotice(String email, String rawToken) {
    }
}
