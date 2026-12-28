package com.gymforge.controller;

import com.gymforge.dto.request.GoogleLoginRequest;
import com.gymforge.dto.request.LoginRequest;
import com.gymforge.dto.response.LoginResponse;
import com.gymforge.exception.ResourceNotFoundException;
import com.gymforge.model.Admin;
import com.gymforge.model.User;
import com.gymforge.repository.AdminRepository;
import com.gymforge.repository.UserRepository;
import com.gymforge.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

//----------------------------------------------------------------------//
// AuthController (EGYELŐRE csak teszt: látjuk, hogy a token generálás működik)

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminRepository adminRepository;


    @GetMapping("/test-token")
    public String testToken() {
        return jwtUtil.generateToken(1, "teszt@teszt.hu", "USER");
    }


@PostMapping("/Userlogin")
public ResponseEntity<LoginResponse> Userlogin(@Valid @RequestBody LoginRequest request) {

    User user = userRepository.GetUserByEmailorUsername(request.getIdentifier())
            .orElseThrow(() -> new ResourceNotFoundException("Hibás email/felhasználó név vagy jelszó"));

    if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
        throw new ResourceNotFoundException("Hibás email/felhasználónév vagy jelszó");
    }

    String token = jwtUtil.generateToken(user.getId(), user.getEmail(), "USER");

    return ResponseEntity.ok(new LoginResponse(token));

}

@PostMapping("/Adminlogin")
public ResponseEntity<LoginResponse> Adminlogin(@Valid @RequestBody LoginRequest request) {

    Admin admin = adminRepository.GetAdminByEmailorUsername(request.getIdentifier())
            .orElseThrow(() -> new ResourceNotFoundException("Hibás email/felhasználó név vagy jelszó"));

    if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
        throw new ResourceNotFoundException("Hibás email/felhasználónév vagy jelszó");
    }

    String token = jwtUtil.generateToken(admin.getId(), admin.getEmail(), "ADMIN"); //Lehet rosszul írtam az admint

    return ResponseEntity.ok(new LoginResponse(token));

}

@Value("${google.client-id}")
private final String googleClientId;

@PostMapping("/google")
    public ResponseEntity<LoginResponse> googleLogin(@RequestBody GoogleLoginRequest request){
        if (request == null || request.getCredential() == null || request.getCredential().isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        GoogleTokenPayload payload = verifyGoogleIdToken(request.getCredential());
        if(payload == null || !payload.emailVerified() || payload.email() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userRepository.GetUserByEmailorUsername(payload.email())
                .orElseThrow(() -> new ResourceNotFoundException("Nincs ilyen fiók regisztrálva"));

        if(Boolean.FALSE.equals(user.getIsActive()) || Boolean.TRUE.equals(user.getIsDeleted())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), "USER");
        return ResponseEntity.ok(new LoginResponse(token));
}

    private GoogleTokenPayload verifyGoogleIdToken(String idToken){
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" +
                    java.net.URLEncoder.encode(idToken, StandardCharsets.UTF_8);

        java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(url))
                .GET()
                .build();

                java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
                java.net.http.HttpResponse<String> resp =
                        client.send(req, java.net.http.HttpResponse.BodyHandlers.ofString());

            if(resp.statusCode() != 200){
                return null;
            }

            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode json = mapper.readTree(resp.body());

            String email = json.path("email").asText(null);
            boolean emailVerified = "true".equalsIgnoreCase(json.path("email.verified").asText("false"));

            return new GoogleTokenPayload(email, emailVerified);
        } catch (Exception e){
            return null;
        }
    }


    private record GoogleTokenPayload(String email, boolean emailVerified){

    }

}



//----------------------------------------------------------------------//
