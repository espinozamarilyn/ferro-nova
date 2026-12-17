package com.ferreteria.apiferreteria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntitySale;

@Repository
public interface RepositorySale extends JpaRepository<EntitySale, String> {

    List<EntitySale> findAllByOrderBySaleDateDesc();

    List<EntitySale> findAllByUser_IdUserOrderBySaleDateDesc(String idUser);
}