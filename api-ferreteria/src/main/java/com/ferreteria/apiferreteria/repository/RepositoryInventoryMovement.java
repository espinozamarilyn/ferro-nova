
package com.ferreteria.apiferreteria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityInventoryMovement;

@Repository
public interface RepositoryInventoryMovement
        extends JpaRepository<EntityInventoryMovement, String>,
                RepositoryInventoryMovementCustom {
}
