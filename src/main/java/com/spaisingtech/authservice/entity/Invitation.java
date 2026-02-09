package com.spaisingtech.authservice.entity;

import com.spaisingtech.authservice.enums.InvitationStatus;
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

    @Column(name = "invite_token_hash", nullable = false)
    private String inviteTokenHash;

    @Enumerated(EnumType.STRING)
    private InvitationStatus status;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "last_sent_at")
    private Instant lastSentAt;

    @Column(name = "expiry_date", nullable = false)
    private Instant expiryDate;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "resend_count")
    private int resendCount;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
