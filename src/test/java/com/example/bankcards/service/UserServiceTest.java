package com.example.bankcards.service;

import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.entity.AuthorityEntity;
import com.example.bankcards.entity.UserEntity;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.AuthorityRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JWTTokenService;
import com.example.bankcards.util.Role;
import com.example.bankcards.util.UserRegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthorityRepository authorityRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private JWTTokenService tokenService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
                userRepository,
                authorityRepository,
                authenticationManager,
                modelMapper,
                tokenService,
                passwordEncoder
        );
    }

    @Test
    void createUser_ShouldCreateUserAndReturnId_WhenUsernameDoesNotExist() {
        String rawPassword = "password123";
        String encodedPassword = "password123";
        Long userId = 1L;
        String username = "testuser";

        UserRegisterRequest request = new UserRegisterRequest();
        request.setUsername(username);
        request.setPassword(rawPassword);
        request.setFirstName("Test");
        request.setLastName("User");

        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);
        userEntity.setUsername(username);
        userEntity.setPassword(encodedPassword);

        AuthorityEntity authorityEntity = AuthorityEntity.builder()
                .id(1L)
                .username(username)
                .authority(Role.ROLE_USER)
                .build();

        UserDTO expectedDto = new UserDTO();
        expectedDto.setId(userId);

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(modelMapper.map(request, UserEntity.class)).thenReturn(userEntity);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(authorityRepository.save(any(AuthorityEntity.class))).thenReturn(authorityEntity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);

        Long result = userService.createUser(request);

        assertEquals(userId, result);

        verify(userRepository).findByUsername(username);
        verify(authorityRepository).save(any(AuthorityEntity.class));
        verify(passwordEncoder).encode(rawPassword);
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenUsernameAlreadyExists() {
        String username = "existinguser";
        UserRegisterRequest request = new UserRegisterRequest();
        request.setUsername(username);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(new UserEntity()));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            userService.createUser(request);
        });

        assertEquals("Username already exists", thrown.getMessage());
        verify(userRepository).findByUsername(username);
        verify(authorityRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsAreValid() {
        String username = "testuser";
        String password = "password123";
        String token = "jwt-token";

        UserEntity userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername(username);

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(userEntity));
        when(tokenService.generateToken(userEntity)).thenReturn(token);

        String result = userService.login(username, password);

        assertEquals(token, result);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByUsername(username);
        verify(tokenService).generateToken(userEntity);
    }

    @Test
    void login_ShouldThrowException_WhenAuthenticationFails() {
        String username = "testuser";
        String password = "wrongpassword";

        doThrow(new BadCredentialsException("Bad credentials")).when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        assertThrows(BadCredentialsException.class, () -> {
            userService.login(username, password);
        });

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByUsername(any());
        verify(tokenService, never()).generateToken(any());
    }

    @Test
    void getUser_ShouldReturnUserDTO_WhenUserExists() {
        Long userId = 1L;
        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);

        UserDTO expectedDto = new UserDTO();
        expectedDto.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(modelMapper.map(userEntity, UserDTO.class)).thenReturn(expectedDto);

        UserDTO result = userService.getUser(userId);

        assertEquals(expectedDto, result);
        verify(userRepository).findById(userId);
        verify(modelMapper).map(userEntity, UserDTO.class);
    }

    @Test
    void getUser_ShouldThrowsNotFoundException_WhenUserDoesNotExist() {
        Long userId = 999L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> {userService.getUser(userId);});
        verify(userRepository).findById(userId);
        verify(modelMapper, never()).map(any(), eq(UserDTO.class));
    }
}