package com.spaisingtech.authservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @Column(name = "id", columnDefinition = "CHAR(36)")
    private String id;

    @Column(name = "organization_id", columnDefinition = "CHAR(36)")
    private String organizationId;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id", columnDefinition = "CHAR(36)")
    private String entityId;

    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "performed_by_user_id", columnDefinition = "CHAR(36)", nullable = false)
    private String performedByUserId;

    @Column(name = "performed_ip", length = 45, nullable = false)
    private String performedIp;

    @Column(name = "timestamp", updatable = false)
    private Instant timestamp;

    @Column(name = "details", columnDefinition = "JSON")
    private String details;

    @PrePersist
    void onCreate() {
        this.timestamp = Instant.now();
    }
}
