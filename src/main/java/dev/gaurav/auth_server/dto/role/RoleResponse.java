package dev.gaurav.auth_server.dto.role;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class RoleResponse {
    UUID id;
    String name;
    String description;
    Instant createdAt;
    Instant updatedAt;
}