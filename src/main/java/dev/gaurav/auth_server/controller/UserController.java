package dev.gaurav.auth_server.controller;

import dev.gaurav.auth_server.entity.Role;
import dev.gaurav.auth_server.entity.User;
import dev.gaurav.auth_server.repository.RoleRepository;
import dev.gaurav.auth_server.repository.UserRepository;
import dev.gaurav.auth_server.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserService userService;

    @GetMapping
    public List<User> list() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable UUID id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<User> register(@RequestBody RegisterUserRequest request) {
        User saved = userService.registerUser(request.getUsername(), request.getEmail(), request.getPassword());
        return ResponseEntity.created(URI.create("/api/users/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable UUID id, @RequestBody UpdateUserRequest request) {
        return userRepository.findById(id)
                .map(existing -> {
                    if (request.getUsername() != null) existing.setUsername(request.getUsername());
                    if (request.getEmail() != null) existing.setEmail(request.getEmail());
                    if (request.getPassword() != null) existing.setPassword(request.getPassword());
                    if (request.getEnabled() != null) existing.setEnabled(request.getEnabled());

                    if (request.getRoleNames() != null) {
                        Set<Role> roles = request.getRoleNames().stream()
                                .map(name -> roleRepository.findByName(name)
                                        .orElseThrow(() -> new NoSuchElementException("Role not found: " + name)))
                                .collect(Collectors.toCollection(LinkedHashSet::new));
                        existing.setRoles(roles);
                    }

                    User saved = userRepository.save(existing);
                    return ResponseEntity.ok(saved);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Data
    public static class RegisterUserRequest {
        private String username;
        private String email;
        private String password;
    }

    @Data
    public static class UpdateUserRequest {
        private String username;
        private String email;
        private String password;
        private Boolean enabled;
        private Set<String> roleNames;
    }
}
