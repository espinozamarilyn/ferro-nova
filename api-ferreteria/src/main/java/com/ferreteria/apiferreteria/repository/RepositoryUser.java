
package com.ferreteria.apiferreteria.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityUser;
import com.ferreteria.apiferreteria.staticdata.EnumRole;

@Repository
public interface RepositoryUser
        extends JpaRepository<EntityUser, String> {

    Optional<EntityUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdUserNot(
        String email,
        String idUser
    );

    List<EntityUser> findAllByOrderByCreatedAtDesc();

    long countByRoleAndStatusTrue(EnumRole role);
}
