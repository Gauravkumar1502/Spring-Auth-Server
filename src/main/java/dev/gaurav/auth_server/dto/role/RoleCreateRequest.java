package dev.gaurav.auth_server.dto.role;

import lombok.Data;

@Data
public class RoleCreateRequest {
    private String name;
    private String description;
}