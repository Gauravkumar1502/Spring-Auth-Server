package dev.gaurav.auth_server.controller;

import dev.gaurav.auth_server.dto.role.RoleCreateRequest;
import dev.gaurav.auth_server.dto.role.RoleResponse;
import dev.gaurav.auth_server.dto.role.RoleUpdateRequest;
import dev.gaurav.auth_server.entity.Role;
import dev.gaurav.auth_server.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleRepository roleRepository;

    private RoleResponse toResponse(Role role) {
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }

    @GetMapping
    public List<RoleResponse> list() {
        return roleRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleResponse> get(@PathVariable UUID id) {
        return roleRepository.findById(id)
                .map(role -> ResponseEntity.ok(toResponse(role)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Role> create(@RequestBody RoleCreateRequest request) {
        if (roleRepository.existsByName(request.getName())) {
            throw new RuntimeException("Role already exists");
        }
        Role role = new Role();
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        Role saved = roleRepository.save(role);
        return ResponseEntity
                .created(URI.create("/api/roles/" + saved.getId())) // Location header
                .body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleResponse> update(@PathVariable UUID id, @RequestBody RoleUpdateRequest request) {
        return roleRepository.findById(id)
                .map(existing -> {
                    if (request.getName() != null) existing.setName(request.getName());
                    if (request.getDescription() != null) existing.setDescription(request.getDescription());
                    Role saved = roleRepository.save(existing);
                    return ResponseEntity.ok(toResponse(saved));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!roleRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        roleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
