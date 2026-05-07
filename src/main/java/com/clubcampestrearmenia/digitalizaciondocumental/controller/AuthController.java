package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.LoginRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.LoginResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.User;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.security.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);

        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Construir response con TODOS los campos necesarios
        LoginResponse response = new LoginResponse(
                jwt,
                user.getUserId(),                    // ← AGREGAR
                user.getUsername(),
                user.getFullName(),
                user.getRole().getRoleId(),          // ← AGREGAR
                user.getRole().getRoleName(),
                user.getRole().getIsAdmin(),         // ← AGREGAR
                user.getPrimaryArea().getAreaId(),
                user.getPrimaryArea().getAreaName()
        );

        return ResponseEntity.ok(response);
    }
}