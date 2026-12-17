package com.ferreteria.apiferreteria.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tsaledetail")
@Getter
@Setter
@NoArgsConstructor
public class EntitySaleDetail {

    @Id
    @Column(name = "idSaleDetail", length = 36, nullable = false)
    private String idSaleDetail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idSale", nullable = false)
    private EntitySale sale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idProduct", nullable = false)
    private EntityProduct product;

    @Column(name = "quantity", precision = 12, scale = 3, nullable = false)
    private BigDecimal quantity;

    @Column(name = "unitPrice", precision = 12, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "subtotal", precision = 12, scale = 2, nullable = false)
    private BigDecimal subtotal;
}