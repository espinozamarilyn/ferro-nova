package com.ferreteria.apiferreteria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntitySaleDetail;

@Repository
public interface RepositorySaleDetail
        extends JpaRepository<EntitySaleDetail, String> {
}