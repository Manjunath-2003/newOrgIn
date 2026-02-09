package com.spaisingtech.authservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "qr_scans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QrScan {

    @Id
    @Column(name = "id", columnDefinition = "CHAR(36)")
    private String id;

    @Column(name = "organization_id", columnDefinition = "CHAR(36)", nullable = false)
    private String organizationId;

    @Column(name = "qr_code_id", columnDefinition = "CHAR(36)", nullable = false)
    private String qrCodeId;

    @Column(name = "scanned_by", columnDefinition = "CHAR(36)")
    private String scannedByUserId;

    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;
}

