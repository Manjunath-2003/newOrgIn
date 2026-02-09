package com.spaisingtech.authservice.entity;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionId implements Serializable {

    private Integer roleId;
    private Integer permissionId;
}
