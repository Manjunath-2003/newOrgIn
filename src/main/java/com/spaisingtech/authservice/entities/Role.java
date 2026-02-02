package com.spaisingtech.authservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "roles")
@Getter
@Setter
public class Role {

    @Id
    @TableGenerator(
            name = "role_id_gen",
            table = "id_generator",
            pkColumnName = "gen_name",
            valueColumnName = "gen_value",
            pkColumnValue = "roles",
            allocationSize = 1
    )
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "role_id_gen")
    private Long id;

    @Column(unique = true)
    private String name;
}
