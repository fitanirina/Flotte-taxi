package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CreateUserRequest;
import com.example.taxifleet.dto.request.UpdateUserRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.UserResponse;
import com.example.taxifleet.entity.Role;
import org.springframework.data.domain.Pageable;

public interface UserService {

    /** Liste paginée des comptes (filtre par rôle optionnel). */
    PageResponse<UserResponse> list(Role role, Pageable pageable);

    /** Création d'un compte (ADMIN uniquement). */
    UserResponse create(CreateUserRequest request);

    /** Mise à jour partielle d'un compte (ADMIN uniquement). */
    UserResponse update(Long id, UpdateUserRequest request);
}
