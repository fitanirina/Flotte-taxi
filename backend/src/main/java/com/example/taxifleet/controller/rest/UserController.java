package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.CreateUserRequest;
import com.example.taxifleet.dto.request.UpdateUserRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.UserResponse;
import com.example.taxifleet.entity.Role;
import com.example.taxifleet.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Gestion des comptes utilisateurs — réservée à l'ADMIN
 * (double vérification : URL dans SecurityConfig + @PreAuthorize).
 */
@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** GET /api/v1/users?role=MANAGER — liste paginée (filtre par rôle optionnel). */
    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> list(
            @RequestParam(required = false) Role role,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(userService.list(role, pageable));
    }

    /** POST /api/v1/users — création d'un compte (201 + en-tête Location). */
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse created = userService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/users/" + created.id()))
                .body(created);
    }

    /** PATCH /api/v1/users/{id} — mise à jour partielle (nom, e-mail, rôle, activation). */
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.update(id, request));
    }
}
