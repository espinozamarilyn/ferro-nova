
package com.ferreteria.apiferreteria.repository;

import java.util.List;

import com.ferreteria.apiferreteria.entity.EntityInventoryMovement;

public interface RepositoryInventoryMovementCustom {

    List<EntityInventoryMovement> search(
        String idProduct,
        String movementType
    );
}
