package com.gymforge.controller;


import com.gymforge.dto.request.CreatePasswordResetsRequest;
import com.gymforge.dto.response.PasswordResetsResponse;
import com.gymforge.service.PasswordResetsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/PasswordReset")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetsService passwordResetsService;

    @PostMapping
    public ResponseEntity<PasswordResetsResponse> createPasswordReset(@Valid @RequestBody CreatePasswordResetsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(passwordResetsService.createpassword_resets(request));
    }
}


