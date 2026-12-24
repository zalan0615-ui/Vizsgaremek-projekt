package com.gymforge.security;

import com.gymforge.model.Admin;
import com.gymforge.repository.AdminRepository;
import com.gymforge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthUserService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;

    public record AuthUser(Integer id, String passwordHash, String role) {}

    public Optional<AuthUser> findByEmail(String email) {
        Optional<Admin> admin = adminRepository.getAdminByEmail(email);
        if (admin.isPresent()) { //!
            Admin a = admin.get();
            return Optional.of(new AuthUser(a.getId(), a.getPasswordHash(), "ADMIN"));

        }
        return Optional.empty();
    }
}
