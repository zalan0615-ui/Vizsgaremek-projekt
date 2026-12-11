package com.gymforge.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePasswordResetsRequest {


    @NotBlank(message = "Az email megadása kötelező")
    @Email(message = "Nem érvényes email formátum")
    @Size(max = 150)
    private String email;
}
