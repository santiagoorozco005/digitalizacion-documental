package com.clubcampestrearmenia.digitalizaciondocumental.service;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.ChangePasswordRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.UserCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.UserUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.UserDetailResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    // Crear usuario
    UserDetailResponse createUser(UserCreateRequest request);

    // Obtener todos los usuarios
    List<UserResponse> getAllUsers();

    // Obtener usuarios activos
    List<UserResponse> getActiveUsers();

    // Obtener usuario por ID
    UserDetailResponse getUserById(Long userId);

    // Obtener usuarios por área
    List<UserResponse> getUsersByArea(Long areaId);

    // Actualizar usuario
    UserDetailResponse updateUser(Long userId, UserUpdateRequest request);

    // Cambiar contraseña (solo admin)
    void changePassword(Long userId, ChangePasswordRequest request);

    // Activar/Desactivar usuario
    UserDetailResponse toggleUserStatus(Long userId);

    // Eliminar usuario (soft delete)
    void deleteUser(Long userId);
}