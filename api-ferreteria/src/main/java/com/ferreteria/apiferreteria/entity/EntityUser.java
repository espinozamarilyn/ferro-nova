
package com.ferreteria.apiferreteria.entity;

import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.staticdata.EnumRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tuser")
@Getter
@Setter
@NoArgsConstructor
public class EntityUser {

    @Id
    @Column(name = "idUser", length = 36, nullable = false)
    private String idUser;

    @Column(name = "firstName", length = 70, nullable = false)
    private String firstName;

    @Column(name = "surName", length = 70, nullable = false)
    private String surName;

    @Column(name = "email", length = 100, nullable = false)
    private String email;

    @Column(name = "password", length = 255, nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 50, nullable = false)
    private EnumRole role;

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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
