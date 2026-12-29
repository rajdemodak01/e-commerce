package com.tcs.ecommerce.common.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@MappedSuperclass
public abstract class BaseEntity {
    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private UUID id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "last_updated_at", nullable = false)
    private LocalDateTime lastUpdatedAt;


    protected void onCreate() {
        lastUpdatedAt = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    protected void onCreateOrUpdate() {
        lastUpdatedAt = LocalDateTime.now();
    }


}
