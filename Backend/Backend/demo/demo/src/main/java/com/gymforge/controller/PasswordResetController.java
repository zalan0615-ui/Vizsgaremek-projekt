package com.gymforge.controller;


import com.gymforge.dto.request.CreatePasswordResetsRequest;
import com.gymforge.dto.request.ResetPasswordRequest;
import com.gymforge.dto.request.UpdateUserRequest;
import com.gymforge.dto.response.PasswordResetsResponse;
import com.gymforge.dto.response.UserResponse;
import com.gymforge.service.PasswordResetsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/PasswordReset")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetsService passwordResetsService;

    @PostMapping
    public ResponseEntity<PasswordResetsResponse> createPasswordReset(@Valid @RequestBody CreatePasswordResetsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(passwordResetsService.createpassword_resets(request));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deletepassword_resets(@PathVariable Integer userId) {
        passwordResetsService.deletepassword_resets(userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/attempts/{userId}")
    public ResponseEntity<Void> incrementAttemptspassword_resets(@PathVariable Integer userId) {
        passwordResetsService.incrementAttemptspassword_resets(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/confirm")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetsService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

}

