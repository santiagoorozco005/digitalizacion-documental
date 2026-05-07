package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.ChangePasswordRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.UserCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.UserUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.MessageResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.UserDetailResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.UserResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // Crear usuario (solo admin)
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<UserDetailResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserDetailResponse response = userService.createUser(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Obtener todos los usuarios (solo admin)
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // Obtener usuarios activos (solo admin)
    @GetMapping("/active")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<UserResponse>> getActiveUsers() {
        List<UserResponse> users = userService.getActiveUsers();
        return ResponseEntity.ok(users);
    }

    // Obtener usuario por ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserDetailResponse> getUserById(@PathVariable Long userId) {
        UserDetailResponse user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    // Obtener usuarios por área
    @GetMapping("/area/{areaId}")
    public ResponseEntity<List<UserResponse>> getUsersByArea(@PathVariable Long areaId) {
        List<UserResponse> users = userService.getUsersByArea(areaId);
        return ResponseEntity.ok(users);
    }

    // Actualizar usuario (solo admin)
    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<UserDetailResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request) {
        UserDetailResponse response = userService.updateUser(userId, request);
        return ResponseEntity.ok(response);
    }

    // Cambiar contraseña (solo admin)
    @PatchMapping("/{userId}/password")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<MessageResponse> changePassword(
            @PathVariable Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userId, request);
        return ResponseEntity.ok(new MessageResponse("Contraseña actualizada exitosamente"));
    }

    // Activar/Desactivar usuario (solo admin)
    @PatchMapping("/{userId}/toggle-status")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<UserDetailResponse> toggleUserStatus(@PathVariable Long userId) {
        UserDetailResponse response = userService.toggleUserStatus(userId);
        return ResponseEntity.ok(response);
    }

    // Eliminar usuario (soft delete - solo admin)
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<MessageResponse> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(new MessageResponse("Usuario desactivado exitosamente"));
    }
}