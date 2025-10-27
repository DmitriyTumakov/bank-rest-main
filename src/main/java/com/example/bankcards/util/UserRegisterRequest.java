package com.example.bankcards.util;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserRegisterRequest {

    @Schema(description = "Имя пользователя")
    private String username;

    @Schema(description = "Имя")
    private String firstName;

    @Schema(description = "Фамилия")
    private String lastName;

    @Schema(description = "Пароль")
    private String password;
}
