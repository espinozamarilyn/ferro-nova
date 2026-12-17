
package com.ferreteria.apiferreteria.business;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ferreteria.apiferreteria.entity.EntityAudit;
import com.ferreteria.apiferreteria.repository.RepositoryAudit;

@Service
public class BusinessAudit {

    private final RepositoryAudit repositoryAudit;

    public BusinessAudit(RepositoryAudit repositoryAudit) {
        this.repositoryAudit = repositoryAudit;
    }

    @Transactional
    public void register(
            String idUser,
            String action,
            String module,
            String description) {

        EntityAudit entityAudit = new EntityAudit();

        entityAudit.setIdAudit(UUID.randomUUID().toString());
        entityAudit.setIdUser(idUser);
        entityAudit.setAction(action);
        entityAudit.setModule(module);
        entityAudit.setDescription(description);

        repositoryAudit.save(entityAudit);
    }
}
