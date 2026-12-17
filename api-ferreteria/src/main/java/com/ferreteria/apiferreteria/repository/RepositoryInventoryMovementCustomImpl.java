
package com.ferreteria.apiferreteria.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityInventoryMovement;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class RepositoryInventoryMovementCustomImpl
        implements RepositoryInventoryMovementCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<EntityInventoryMovement> search(
            String idProduct,
            String movementType) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<EntityInventoryMovement> query =
            cb.createQuery(EntityInventoryMovement.class);

        Root<EntityInventoryMovement> root =
            query.from(EntityInventoryMovement.class);

        var product = root.join("product");

        List<Predicate> predicates = new ArrayList<>();

        if (idProduct != null && !idProduct.isBlank()) {
            predicates.add(
                cb.equal(product.get("idProduct"), idProduct)
            );
        }

        if (movementType != null && !movementType.isBlank()) {
            predicates.add(
                cb.equal(
                    root.get("movementType"),
                    movementType.trim().toUpperCase()
                )
            );
        }

        query.select(root)
            .where(predicates.toArray(new Predicate[0]))
            .orderBy(cb.desc(root.get("createdAt")));

        return entityManager.createQuery(query).getResultList();
    }
}
