package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CreateUserRequest;
import com.example.taxifleet.dto.request.UpdateUserRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.UserResponse;
import com.example.taxifleet.entity.Role;
import com.example.taxifleet.entity.User;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.ConflictException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.UserMapper;
import com.example.taxifleet.repository.UserRepository;
import com.example.taxifleet.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(Role role, Pageable pageable) {
        Page<User> page = (role == null)
                ? userRepository.findAll(pageable)
                : userRepository.findByRole(role, pageable);
        return PageResponse.of(page.map(UserMapper::toResponse));
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Ce nom d'utilisateur existe déjà");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setRole(request.role());
        user.setEnabled(true);

        User saved = userRepository.save(user);
        return UserMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + id));

        if (request.fullName() == null && request.email() == null
                && request.role() == null && request.enabled() == null) {
            throw new BusinessException("Aucune modification fournie");
        }

        if (request.fullName() != null) {
            user.setFullName(request.fullName());
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.role() != null) {
            user.setRole(request.role());
        }
        if (request.enabled() != null) {
            user.setEnabled(request.enabled());
        }

        User saved = userRepository.save(user);
        return UserMapper.toResponse(saved);
    }
}
