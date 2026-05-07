package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.ChangePasswordRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.UserCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.UserUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.UserDetailResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.UserResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Area;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Role;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.User;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.DuplicateResourceException;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.ResourceNotFoundException;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.AreaRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.RoleRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetailResponse createUser(UserCreateRequest request) {
        // Validar que no exista el username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Usuario", "username", request.getUsername());
        }

        // Obtener área
        Area area = areaRepository.findById(request.getPrimaryAreaId())
                .orElseThrow(() -> new ResourceNotFoundException("Área", "id", request.getPrimaryAreaId()));

        // Obtener rol
        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Rol", "id", request.getRoleId()));

        // Crear usuario
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPrimaryArea(area);
        user.setRole(role);
        user.setIsActive(true);

        User savedUser = userRepository.save(user);

        return mapToDetailResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getActiveUsers() {
        return userRepository.findAll()
                .stream()
                .filter(User::getIsActive)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetailResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        return mapToDetailResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByArea(Long areaId) {
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getPrimaryArea().getAreaId().equals(areaId))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserDetailResponse updateUser(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        // Actualizar nombre completo
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        // Actualizar área primaria
        if (request.getPrimaryAreaId() != null) {
            Area area = areaRepository.findById(request.getPrimaryAreaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Área", "id", request.getPrimaryAreaId()));
            user.setPrimaryArea(area);
        }

        // Actualizar rol
        if (request.getRoleId() != null) {
            Role role = roleRepository.findById(request.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Rol", "id", request.getRoleId()));
            user.setRole(role);
        }

        // Actualizar estado
        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }

        User updatedUser = userRepository.save(user);
        return mapToDetailResponse(updatedUser);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public UserDetailResponse toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        user.setIsActive(!user.getIsActive());
        User updatedUser = userRepository.save(user);

        return mapToDetailResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        // Soft delete
        user.setIsActive(false);
        userRepository.save(user);
    }

    // Métodos auxiliares de mapeo

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setUserId(user.getUserId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setPrimaryAreaId(user.getPrimaryArea().getAreaId());
        response.setPrimaryAreaName(user.getPrimaryArea().getAreaName());
        response.setRoleId(user.getRole().getRoleId());
        response.setRoleName(user.getRole().getRoleName());
        response.setIsAdmin(user.getRole().getIsAdmin());
        response.setIsActive(user.getIsActive());
        response.setCreatedAt(user.getCreatedAt());
        response.setLastLogin(user.getLastLogin());

        // Contar permisos adicionales
        int permissionsCount = userPermissionRepository.findByUserUserIdAndIsActiveTrue(user.getUserId()).size();
        response.setTotalPermissions(permissionsCount);

        return response;
    }

    private UserDetailResponse mapToDetailResponse(User user) {
        UserDetailResponse response = new UserDetailResponse();
        response.setUserId(user.getUserId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setPrimaryAreaId(user.getPrimaryArea().getAreaId());
        response.setPrimaryAreaName(user.getPrimaryArea().getAreaName());
        response.setRoleId(user.getRole().getRoleId());
        response.setRoleName(user.getRole().getRoleName());
        response.setIsAdmin(user.getRole().getIsAdmin());
        response.setIsActive(user.getIsActive());
        response.setCreatedAt(user.getCreatedAt());
        response.setLastLogin(user.getLastLogin());

        // Mapear permisos
        List<PermissionResponse> permissions = userPermissionRepository
                .findByUserUserIdAndIsActiveTrue(user.getUserId())
                .stream()
                .map(this::mapPermissionToResponse)
                .collect(Collectors.toList());

        response.setPermissions(permissions);

        return response;
    }

    private PermissionResponse mapPermissionToResponse(UserPermission permission) {
        PermissionResponse response = new PermissionResponse();
        response.setPermissionId(permission.getPermissionId());
        response.setUserId(permission.getUser().getUserId());
        response.setUsername(permission.getUser().getUsername());
        response.setAreaId(permission.getArea().getAreaId());
        response.setAreaName(permission.getArea().getAreaName());
        response.setCanView(permission.getCanView());
        response.setCanUpload(permission.getCanUpload());
        response.setCanCreateFolders(permission.getCanCreateFolders());
        response.setCanAssignDocs(permission.getCanAssignDocs());
        response.setGrantedByUsername(permission.getGrantedBy().getUsername());
        response.setGrantedAt(permission.getGrantedAt());
        response.setExpiresAt(permission.getExpiresAt());
        response.setIsActive(permission.getIsActive());

        // Calcular si está expirado
        response.setIsExpired(permission.getExpiresAt() != null &&
                LocalDateTime.now().isAfter(permission.getExpiresAt()));

        // Es permanente si no tiene fecha de expiración
        response.setIsPermanent(permission.getExpiresAt() == null);

        return response;
    }
}