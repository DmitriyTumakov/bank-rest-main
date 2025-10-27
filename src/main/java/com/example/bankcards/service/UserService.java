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
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final AuthenticationManager authenticationManager;
    private final ModelMapper modelMapper;
    private final JWTTokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public Long createUser(UserRegisterRequest userRequest) {
        if (userRepository.findByUsername(userRequest.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        AuthorityEntity authorityEntity = AuthorityEntity.builder()
                .username(userRequest.getUsername())
                .authority(Role.ROLE_USER).build();
        authorityRepository.save(authorityEntity);

        UserEntity userEntity = modelMapper.map(userRequest, UserEntity.class);
        userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        userEntity.setAuthority(authorityEntity);
        userEntity.setEnabled(true);
        userRepository.save(userEntity);
        return userEntity.getId();
    }

    public String login(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

        UserEntity userEntity = userRepository.findByUsername(username).orElse(null);

        return tokenService.generateToken(userEntity);
    }

    public UserDTO getUser(Long id) {
        UserEntity userEntity = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        return modelMapper.map(userEntity, UserDTO.class);
    }
}
