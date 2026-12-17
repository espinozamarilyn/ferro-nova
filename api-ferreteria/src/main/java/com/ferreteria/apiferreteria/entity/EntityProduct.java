
package com.ferreteria.apiferreteria.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tproduct")
@Getter
@Setter
@NoArgsConstructor
public class EntityProduct {

    @Id
    @Column(name = "idProduct", length = 36, nullable = false)
    private String idProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idCategory", nullable = false)
    private EntityCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idBrand")
    private EntityBrand brand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUnit", nullable = false)
    private EntityUnit unit;

    @Column(name = "code", length = 30, nullable = false, unique = true)
    private String code;

    @Column(name = "barcode", length = 50, unique = true)
    private String barcode;

    @Column(name = "name", length = 150, nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "purchasePrice", precision = 12, scale = 2, nullable = false)
    private BigDecimal purchasePrice = BigDecimal.ZERO;

    @Column(name = "salePrice", precision = 12, scale = 2, nullable = false)
    private BigDecimal salePrice = BigDecimal.ZERO;

    @Column(name = "stock", precision = 12, scale = 3, nullable = false)
    private BigDecimal stock = BigDecimal.ZERO;

    @Column(name = "minStock", precision = 12, scale = 3, nullable = false)
    private BigDecimal minStock = BigDecimal.ZERO;

    @Column(name = "status", nullable = false)
    private Boolean status = true;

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

        if (stock == null) {
            stock = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
