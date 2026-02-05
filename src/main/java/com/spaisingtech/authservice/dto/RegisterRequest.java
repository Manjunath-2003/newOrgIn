package com.spaisingtech.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Organization id is required")
    @Schema(description = "Organization id", example = "org-001")
    private String organizationId;

    @NotBlank(message = "User type is required")
    @Schema(description = "User type", example = "EMPLOYEE")
    private String userType;

    @Schema(description = "Supplier id (for supplier users)", example = "sup-101")
    private String supplierId;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100)
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+=!]).+$",
            message = "Password must contain upper, lower, digit, and special character"
    )
    @Schema(description = "Strong password", example = "Jony@123")
    private String password;

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    @Schema(description = "Full name", example = "Jony Doe")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email
    @Size(max = 100)
    @Schema(description = "Email address", example = "jony@example.com")
    private String email;

    @Size(max = 20)
    @Schema(description = "Phone number", example = "9999999999")
    private String phone;

    @Size(max = 50)
    @Schema(description = "Department", example = "IT")
    private String department;

    @Size(max = 50)
    @Schema(description = "Designation", example = "Developer")
    private String designation;

    @Size(max = 50)
    @Schema(description = "Business unit", example = "Engineering")
    private String businessUnit;

    @Size(max = 50)
    @Schema(description = "Tenant identifier", example = "tenant-1")
    private String tenantId;
}
