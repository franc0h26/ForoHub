package com.forohub.service;

import com.forohub.dto.*;
import com.forohub.entity.User;
import com.forohub.exception.BadRequestException;
import com.forohub.exception.ForbiddenException;
import com.forohub.exception.ResourceNotFoundException;
import com.forohub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toUserResponse);
    }
    
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        return toUserResponse(user);
    }
    
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));
        return toUserResponse(user);
    }
    
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request, String currentUsername) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        
        if (!user.getUsername().equals(currentUsername)) {
            throw new ForbiddenException("No tienes permiso para modificar este usuario");
        }
        
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("El email ya está en uso");
            }
            user.setEmail(request.getEmail());
        }
        
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        userRepository.save(user);
        return toUserResponse(user);
    }
    
    @Transactional
    public void deleteUser(Long id, String currentUsername, String currentRole) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        
        boolean isOwner = user.getUsername().equals(currentUsername);
        boolean isAdmin = "ROLE_ADMIN".equals(currentRole);
        
        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("No tienes permiso para eliminar este usuario");
        }
        
        user.setActive(false);
        userRepository.save(user);
    }
    
    public UserResponse toUserResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole())
            .createdAt(user.getCreatedAt())
            .active(user.getActive())
            .build();
    }
}
