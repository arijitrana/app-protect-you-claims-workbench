package com.protectyou.claimsworkbench.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "document")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class Document extends AuditedEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false, foreignKey = @ForeignKey(name = "fk_document_claim_id"))
    private Claim claim;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false, check = @CheckConstraint(constraint = "file_size > 0"))
    private Long fileSize;

    @Column(name = "storage_path", nullable = false, length = 500, unique = true)
    private String storagePath;
}
