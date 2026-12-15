package com.gymforge.dto.request;

import com.gymforge.Validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordRequest {

    @NotBlank(message = "Az email megadása kötelező")
    @Email(message = "Nem érvényes email formátum")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "A kód megadása kötelező")
    @Pattern(regexp = "\\d{6}", message = "A kódnak 6 számjegyből kell állnia")
    private String code;

    @NotBlank(message = "Az új jelszó megadása kötelező")
    @StrongPassword(minLength = 10)
    private String newPassword;
}
