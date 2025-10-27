package com.example.bankcards.util;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserLoginRequest {

    @Schema(description = "Имя пользователя")
    private String username;

    @Schema(description = "Пароль")
    private String password;
}
