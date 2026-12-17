package com.ferreteria.apiferreteria.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ferreteria.apiferreteria.staticdata.EnumPaymentMethod;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tsale")
@Getter
@Setter
@NoArgsConstructor
public class EntitySale {

    @Id
    @Column(name = "idSale", length = 36, nullable = false)
    private String idSale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUser", nullable = false)
    private EntityUser user;

    @Column(name = "saleDate", nullable = false)
    private LocalDateTime saleDate;

    @Column(name = "total", precision = 12, scale = 2, nullable = false)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(name = "paymentMethod", length = 30, nullable = false)
    private EnumPaymentMethod paymentMethod;

    @OneToMany(mappedBy = "sale")
    private List<EntitySaleDetail> details = new ArrayList<>();
}