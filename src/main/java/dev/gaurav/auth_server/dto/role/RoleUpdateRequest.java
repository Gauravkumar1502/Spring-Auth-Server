package dev.gaurav.auth_server.dto.role;

import lombok.Data;

@Data
public class RoleUpdateRequest {
    private String name;
    private String description;
}