package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

public interface PasswordResetService {

    void requestPasswordReset(String email, String requestIp, String userAgent);

    boolean isValidToken(String rawToken);

    void resetPassword(String rawToken, String newPassword);
}
