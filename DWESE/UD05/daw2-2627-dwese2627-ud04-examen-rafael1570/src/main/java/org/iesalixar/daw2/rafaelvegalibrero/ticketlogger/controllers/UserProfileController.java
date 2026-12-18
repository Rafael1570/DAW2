package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.UserProfileDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services.UserProfileService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.security.Principal;
import java.util.Iterator;

@Controller
@Profile("!memory")
@RequestMapping("/profile")
public class UserProfileController {

    private static final String PROFILE_FORM = "views/profile/profile-form";
    private static final int MAX_PHOTO_BYTES = 1024 * 1024;
    private static final int MAX_SOURCE_DIMENSION = 4096;
    private static final int PHOTO_DIMENSION = 512;

    private final UserProfileService profileService;

    public UserProfileController(UserProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public String showProfileForm(Principal principal, Model model) {
        model.addAttribute("profile", profileService.getProfile(principal.getName()));
        return PROFILE_FORM;
    }

    @GetMapping("/photo")
    public ResponseEntity<byte[]> showPhoto(Principal principal, HttpServletRequest request) {
        byte[] photo = profileService.getProfilePhoto(principal.getName());
        if (photo == null) {
            return ResponseEntity.status(302)
                    .location(URI.create(request.getContextPath() + "/images/default-profile.png"))
                    .cacheControl(CacheControl.noStore())
                    .build();
        }
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noStore()).body(photo);
    }

    @PostMapping("/photo")
    public String updatePhoto(@RequestParam("photo") MultipartFile photo, Principal principal,
                              RedirectAttributes redirectAttributes) {
        byte[] image;
        try {
            image = readPhoto(photo);
        } catch (IOException ex) {
            redirectAttributes.addFlashAttribute("profilePhotoInvalid", true);
            return "redirect:/profile";
        }

        profileService.updateProfilePhoto(principal.getName(), image);
        redirectAttributes.addFlashAttribute("profilePhotoSaved", true);
        return "redirect:/profile";
    }

    private byte[] readPhoto(MultipartFile photo) throws IOException {
        if (photo.isEmpty() || photo.getSize() > MAX_PHOTO_BYTES) {
            throw new IOException("Tamaño de foto no válido");
        }
        try (InputStream source = photo.getInputStream();
             MemoryCacheImageInputStream input = new MemoryCacheImageInputStream(source)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IOException("Formato de foto desconocido");
            }
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("png") && !format.equalsIgnoreCase("jpeg")) {
                    throw new IOException("Formato de foto no admitido");
                }
                reader.setInput(input, true, true);
                int largestDimension = Math.max(reader.getWidth(0), reader.getHeight(0));
                if (largestDimension > MAX_SOURCE_DIMENSION) {
                    throw new IOException("Dimensiones de foto no admitidas");
                }
                var options = reader.getDefaultReadParam();
                int sample = Math.ceilDiv(largestDimension, PHOTO_DIMENSION);
                options.setSourceSubsampling(sample, sample, 0, 0);
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                ImageIO.write(reader.read(0, options), "png", output);
                return output.toByteArray();
            } finally {
                reader.dispose();
            }
        }
    }

    @PostMapping
    public String updateProfile(@Valid @ModelAttribute("profile") UserProfileDTO profile,
                                BindingResult bindingResult, Principal principal,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return PROFILE_FORM;
        }

        profileService.updateProfile(principal.getName(), profile);
        redirectAttributes.addFlashAttribute("profileSaved", true);
        return "redirect:/profile";
    }
}
