package org.example.bankapp.controller;

import org.example.bankapp.dto.AuthRequestDto;
import org.example.bankapp.dto.AuthResponseDto;
import org.example.bankapp.entity.User;
import org.example.bankapp.security.JwtTokenProvider;
import org.example.bankapp.service.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserServiceImpl userService;

    /**
     * Аутентификация пользователя. Возвращает JWT-токен и информацию о пользователе.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> authenticateUser(@Valid @RequestBody AuthRequestDto loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtTokenProvider.generateToken(authentication);

        User user = userService.findByUsername(loginRequest.getUsername());
        
        return ResponseEntity.ok(new AuthResponseDto(jwt, user.getUsername(), user.getRole().getId()));
    }

    /**
     * Регистрация пользователя с ролью USER, возврат JWT.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> registerUser(@Valid @RequestBody AuthRequestDto registerRequest) {
        if (userService.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity.badRequest().build();
        }

        User newUser = userService.createUser(registerRequest.getUsername(), registerRequest.getPassword(), "USER");
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(registerRequest.getUsername(), registerRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtTokenProvider.generateToken(authentication);

        return ResponseEntity.ok(new AuthResponseDto(jwt, newUser.getUsername(), newUser.getRole().getId()));
    }

    /**
     * Текущий аутентифицированный пользователь.
     */
    @GetMapping("/me")
    public ResponseEntity<AuthResponseDto> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        
        return ResponseEntity.ok(new AuthResponseDto(null, user.getUsername(), user.getRole().getId()));
    }
} 