package com.gymforge.dto.response;


import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PasswordResetsResponse {
    private Integer id;
    private Integer userId;
    private String codeHash;
    private LocalDateTime expiresAt;
    private Integer attempts;
    private String email;
    private Boolean emailSent;
    private LocalDateTime createdAt;

}
