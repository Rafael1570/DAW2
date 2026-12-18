package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserProfileDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.User;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.UserProfile;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories.UserProfileRepository;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;

    public UserProfileServiceImpl(UserRepository userRepository, UserProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDTO getProfile(String email) {
        return profileRepository.findByUserEmail(email)
                .map(profile -> new UserProfileDTO(profile.getFirstName(), profile.getLastName(),
                        profile.getPhoneNumber(), profile.getBio(), profile.getLocale()))
                .orElseGet(UserProfileDTO::new);
    }

    @Override
    @Transactional
    public void updateProfile(String email, UserProfileDTO changes) {
        UserProfile profile = findOrCreateForUpdate(email);

        profile.setFirstName(changes.getFirstName());
        profile.setLastName(changes.getLastName());
        profile.setPhoneNumber(changes.getPhoneNumber());
        profile.setBio(changes.getBio());
        profile.setLocale(changes.getLocale());
        profileRepository.save(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getProfilePhoto(String email) {
        return profileRepository.findByUserEmail(email).map(UserProfile::getProfilePhoto).orElse(null);
    }

    @Override
    @Transactional
    public void updateProfilePhoto(String email, byte[] photo) {
        UserProfile profile = findOrCreateForUpdate(email);
        profile.setProfilePhoto(photo);
        profileRepository.save(profile);
    }

    private UserProfile findOrCreateForUpdate(String email) {
        // El bloqueo evita crear dos perfiles para la misma cuenta en envíos simultáneos.
        User user = userRepository.findForUpdateByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("La cuenta ya no existe"));
        return profileRepository.findById(user.getId()).orElseGet(() -> new UserProfile(user));
    }
}
