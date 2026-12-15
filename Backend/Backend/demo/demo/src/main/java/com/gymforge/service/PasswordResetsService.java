package com.gymforge.service;

import com.gymforge.dto.request.CreatePasswordResetsRequest;
import com.gymforge.dto.request.ResetPasswordRequest;
import com.gymforge.dto.response.PasswordResetsResponse;
import com.gymforge.exception.ResourceNotFoundException;
import com.gymforge.model.PasswordResets;
import com.gymforge.model.User;
import com.gymforge.repository.PasswordResetsRepository;
import com.gymforge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;


@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetsService {

    private final UserRepository userRepository;
    private final PasswordResetsRepository passwordResetsRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public PasswordResetsResponse createpassword_resets(CreatePasswordResetsRequest request) {

        Integer userId = passwordResetsRepository.getUserIdByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Nincs ilyen email"));

        String code = String.format("%06d", new SecureRandom().nextInt(1_000_000));

        passwordResetsRepository.createPasswordReset(
                userId,
                request.getEmail(),
                passwordEncoder.encode(code)
        );

        PasswordResets saved = findPasswordReset(request.getEmail());

        boolean sent = sendConfirmationEmail(request.getEmail(), code);
        if (sent) {
            passwordResetsRepository.markEmailSent(saved.getId());
        }

        return toResponse(saved);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResets reset = passwordResetsRepository.getPasswordResetByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Érvénytelen vagy lejárt kód"));

        if (reset.getAttempts() >= 5) {
            passwordResetsRepository.deletepassword_resets(reset.getUserId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Érvénytelen vagy lejárt kód");
        }

        if (!passwordEncoder.matches(request.getCode(), reset.getCodeHash())) {
            passwordResetsRepository.incrementAttemptspassword_resets(reset.getUserId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Érvénytelen vagy lejárt kód");
        }

        userRepository.updatePassword(reset.getUserId(), passwordEncoder.encode(request.getNewPassword()));
        passwordResetsRepository.deletepassword_resets(reset.getUserId());
    }


    @Transactional
    public void incrementAttemptspassword_resets(Integer userId) {
        passwordResetsRepository.incrementAttemptspassword_resets(userId);
    }

    @Transactional
    public void deletepassword_resets(Integer userId) {
        passwordResetsRepository.deletepassword_resets(userId);
    }







    //-----------------------------------------

    private boolean sendConfirmationEmail(String to, String code) {
        try {
            String subject = "Jelszó-visszaállítás";
            String text = "Szia!\n\n"
                    + "A jelszó-visszaállításhoz szükséges kódod: " + code + "\n\n"
                    + "A kód 30 percig érvényes.\n"
                    + "Ha nem te kérted, hagyd figyelmen kívül ezt a levelet.\n\n"
                    + "Forge Budapest";
            emailService.sendEmail(to, subject, text);
            return true;
        } catch (Exception e) {
            log.error("A visszaigazoló email küldése nem sikerült", e);
            return false;
        }
    }

    private PasswordResets findPasswordReset(String email) {
        return passwordResetsRepository.getPasswordResetByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("A kód nem található"));
    }

    private PasswordResetsResponse toResponse(PasswordResets passwordResets) {
        return PasswordResetsResponse.builder()
                .id(passwordResets.getId())
                .userId(passwordResets.getUserId())
                .expiresAt(passwordResets.getExpiresAt())
                .attempts(passwordResets.getAttempts())
                .email(passwordResets.getEmail())
                .build();
    }

    private User findActivePasswordReset(Integer id) {
        return passwordResetsRepository.getPasswordresetbyId(id)
                .orElseThrow(() -> new ResourceNotFoundException("A felhasználó nem található"));
    }
}