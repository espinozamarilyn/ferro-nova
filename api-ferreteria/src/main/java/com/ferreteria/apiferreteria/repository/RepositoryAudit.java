
package com.ferreteria.apiferreteria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityAudit;

@Repository
public interface RepositoryAudit
        extends JpaRepository<EntityAudit, String> {
}
