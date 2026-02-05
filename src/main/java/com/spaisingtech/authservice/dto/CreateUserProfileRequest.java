package com.spaisingtech.authservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserProfileRequest {

    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private String designation;
    private String businessUnit;
    private String tenantId;
}
