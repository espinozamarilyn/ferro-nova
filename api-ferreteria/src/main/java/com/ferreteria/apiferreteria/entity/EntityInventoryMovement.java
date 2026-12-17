
package com.ferreteria.apiferreteria.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.staticdata.EnumMovementType;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tinventorymovement")
@Getter
@Setter
@NoArgsConstructor
public class EntityInventoryMovement {

    @Id
    @Column(name = "idInventoryMovement", length = 36, nullable = false)
    private String idInventoryMovement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idProduct", nullable = false)
    private EntityProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUser", nullable = false)
    private EntityUser user;

    @Enumerated(EnumType.STRING)
    @Column(name = "movementType", length = 30, nullable = false)
    private EnumMovementType movementType;

    @Column(name = "quantity", precision = 12, scale = 3, nullable = false)
    private BigDecimal quantity;

    @Column(name = "stockBefore", precision = 12, scale = 3, nullable = false)
    private BigDecimal stockBefore;

    @Column(name = "stockAfter", precision = 12, scale = 3, nullable = false)
    private BigDecimal stockAfter;

    @Column(name = "referenceType", length = 30)
    private String referenceType;

    @Column(name = "referenceId", length = 36)
    private String referenceId;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "createdAt", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updatedAt", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
