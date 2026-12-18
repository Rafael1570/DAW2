package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserProfileDTO;

public interface UserProfileService {

    UserProfileDTO getProfile(String email);

    void updateProfile(String email, UserProfileDTO profile);

    byte[] getProfilePhoto(String email);

    void updateProfilePhoto(String email, byte[] photo);
}
