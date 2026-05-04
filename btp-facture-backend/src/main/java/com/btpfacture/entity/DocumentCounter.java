package com.btpfacture.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Compteur de numérotation séquentielle par tenant, type et année.
 * Garantit des numéros DEV-2026-0001 uniques par tenant.
 * Utilise un verrou pessimiste lors de l'incrémentation pour éviter les
 * doublons.
 */
@Entity
@Table(name = "document_counters")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentCounter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    // 'DEV' pour devis, 'FAC' pour factures
    @Column(name = "type_document", nullable = false, length = 10)
    private String typeDocument;

    @Column(nullable = false)
    private Integer annee;

    @Column(nullable = false)
    @Builder.Default
    private Integer compteur = 0;
}
