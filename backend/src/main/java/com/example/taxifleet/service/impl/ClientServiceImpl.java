package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CreateClientRequest;
import com.example.taxifleet.dto.request.UpdateClientRequest;
import com.example.taxifleet.dto.response.ClientResponse;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.entity.Client;
import com.example.taxifleet.entity.ClientStatus;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.ClientMapper;
import com.example.taxifleet.repository.ClientRepository;
import com.example.taxifleet.service.ClientService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    public ClientServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ClientResponse> list(String q, ClientStatus status, Pageable pageable) {
        Page<Client> page = clientRepository.findAll(buildSearchSpecification(q, status), pageable);
        return PageResponse.of(page.map(ClientMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse get(Long id) {
        return ClientMapper.toResponse(findClient(id));
    }

    @Override
    @Transactional
    public ClientResponse create(CreateClientRequest request) {
        Client client = new Client();
        client.setFirstName(blankToNull(request.firstName()));
        client.setLastName(blankToNull(request.lastName()));
        client.setCompanyName(blankToNull(request.companyName()));
        client.setPhone(request.phone());
        client.setEmail(blankToNull(request.email()));
        client.setAddress(blankToNull(request.address()));
        client.setSector(blankToNull(request.sector()));
        client.setNotes(blankToNull(request.notes()));
        client.setStatus(ClientStatus.ACTIF);

        validateIdentity(client);

        Client saved = clientRepository.save(client);
        return ClientMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ClientResponse update(Long id, UpdateClientRequest request) {
        Client client = findClient(id);

        if (request.firstName() != null) {
            client.setFirstName(blankToNull(request.firstName()));
        }
        if (request.lastName() != null) {
            client.setLastName(blankToNull(request.lastName()));
        }
        if (request.companyName() != null) {
            client.setCompanyName(blankToNull(request.companyName()));
        }
        if (request.phone() != null) {
            client.setPhone(request.phone());
        }
        if (request.email() != null) {
            client.setEmail(blankToNull(request.email()));
        }
        if (request.address() != null) {
            client.setAddress(blankToNull(request.address()));
        }
        if (request.sector() != null) {
            client.setSector(blankToNull(request.sector()));
        }
        if (request.notes() != null) {
            client.setNotes(blankToNull(request.notes()));
        }

        validateIdentity(client);

        Client saved = clientRepository.save(client);
        return ClientMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        Client client = findClient(id);
        client.setStatus(ClientStatus.INACTIF);
        clientRepository.save(client);
    }

    @Override
    @Transactional
    public ClientResponse restore(Long id) {
        Client client = findClient(id);
        client.setStatus(ClientStatus.ACTIF);
        Client saved = clientRepository.save(client);
        return ClientMapper.toResponse(saved);
    }

    // --- Règles métier -----------------------------------------------------

    /**
     * Un client doit être soit un particulier (prénom ET nom),
     * soit une entreprise (raison sociale).
     */
    private void validateIdentity(Client client) {
        boolean isPerson = client.getFirstName() != null && client.getLastName() != null;
        boolean isCompany = client.getCompanyName() != null;
        if (!isPerson && !isCompany) {
            throw new BusinessException(
                    "Renseignez le prénom et le nom du client, ou la raison sociale pour une entreprise");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    // --- Recherche filtrée -------------------------------------------------

    private Specification<Client> buildSearchSpecification(String q, ClientStatus status) {
        final String searchText = (q == null || q.isBlank()) ? null : q.trim().toLowerCase();

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (searchText != null) {
                String pattern = "%" + searchText + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")), pattern),
                        cb.like(cb.lower(root.get("companyName")), pattern),
                        cb.like(cb.lower(root.get("phone")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + id));
    }
}
