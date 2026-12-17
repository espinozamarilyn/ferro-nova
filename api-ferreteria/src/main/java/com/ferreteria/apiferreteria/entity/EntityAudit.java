
package com.ferreteria.apiferreteria.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "taudit")
@Getter
@Setter
@NoArgsConstructor
public class EntityAudit {

    @Id
    @Column(name = "idAudit", length = 36, nullable = false)
    private String idAudit;

    @Column(name = "idUser", length = 36)
    private String idUser;

    @Column(name = "action", length = 80, nullable = false)
    private String action;

    @Column(name = "module", length = 80, nullable = false)
    private String module;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "createdAt", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
