package com.spaisingtech.authservice.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "invitations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invitation {

    @Id
    @Column(name = "id", columnDefinition = "CHAR(36)")
    private String id;

    @Column(name = "organization_id", columnDefinition = "CHAR(36)", nullable = false)
    private String organizationId;

    @Column(name = "invited_by_user_id", columnDefinition = "CHAR(36)", nullable = false)
    private String invitedByUserId;

    @Column(name = "invitee_email", nullable = false)
    private String inviteeEmail;

    @Column(name = "invitee_type", nullable = false)
    private String inviteeType;

    @Column(name = "supplier_id", columnDefinition = "CHAR(36)")
    private String supplierId;

    @Column(name = "role_id", nullable = false)
    private Integer roleId;

    @Column(name = "status")
    private String status;

    @Column(name = "expiry_date")
    private Instant expiryDate;

    @Column(name = "sent_at", updatable = false)
    private Instant sentAt;

    @PrePersist
    void onCreate() {
        this.sentAt = Instant.now();
    }
}

