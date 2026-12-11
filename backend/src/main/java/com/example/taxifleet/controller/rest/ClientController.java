package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.CreateClientRequest;
import com.example.taxifleet.dto.request.UpdateClientRequest;
import com.example.taxifleet.dto.response.ClientResponse;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.entity.ClientStatus;
import com.example.taxifleet.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Gestion des clients (particuliers et entreprises).
 * Lecture : tous les utilisateurs connectés.
 * Écriture : MANAGER et ADMIN uniquement.
 */
@RestController
@RequestMapping("/api/v1/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    /**
     * GET /api/v1/clients?q=…&status=…&page=0&size=20&sort=id,asc
     * Recherche par nom, raison sociale, téléphone ou e-mail.
     */
    @GetMapping
    public ResponseEntity<PageResponse<ClientResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) ClientStatus status,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(clientService.list(q, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ClientResponse> create(@Valid @RequestBody CreateClientRequest request) {
        ClientResponse created = clientService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/clients/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ClientResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody UpdateClientRequest request) {
        return ResponseEntity.ok(clientService.update(id, request));
    }

    /** Désactivation logique (statut INACTIF — aucune suppression physique). */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        clientService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ClientResponse> restore(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.restore(id));
    }
}
