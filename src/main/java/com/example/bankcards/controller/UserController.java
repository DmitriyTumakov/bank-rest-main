package com.example.bankcards.controller;

import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.UserLoginRequest;
import com.example.bankcards.util.UserRegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Operation(summary = "Регистрация аккаунта")
    @PostMapping("/register")
    public ResponseEntity<Long> register(@RequestBody UserRegisterRequest request) {
        return ResponseEntity.ok(userService.createUser(request));
    }

    @Operation(summary = "Авторизация")
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserLoginRequest request) {
        return ResponseEntity.ok(userService.login(request.getUsername(), request.getPassword()));
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Просмотр профиля")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }
}