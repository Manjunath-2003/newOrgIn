package com.spaisingtech.authservice.entity;

import jakarta.persistence.Column;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleId implements Serializable {

    @Column(name = "user_id", columnDefinition = "CHAR(36)")
    private String userId;

    @Column(name = "role_id")
    private Integer roleId;

    @Column(name = "organization_id", columnDefinition = "CHAR(36)")
    private String organizationId;
}
