package com.gymforge.dto.request;

import com.gymforge.Validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {


    //Ha nincs meg a felhasználó név
    @NotBlank(message = "A név megadása kötelező")
    @Size(max = 100)
    private String username;

    //Ha nincs meg az email
    @NotBlank(message = "A email megadása kötelező")
    @Email(message = "Nem érvényes email formátum")
    @Size(max = 150)
    private String email;

    //Ha nincs meg a jelszó
    @NotBlank(message = "A jelszó megadása kötelező")
    @StrongPassword(minLength = 10)
    private String password;
}