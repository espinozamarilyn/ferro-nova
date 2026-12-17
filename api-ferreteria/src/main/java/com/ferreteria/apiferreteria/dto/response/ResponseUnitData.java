package com.ferreteria.apiferreteria.dto.response;

import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.entity.EntityUnit;

public class ResponseUnitData {

    private String idUnit;
    private String name;
    private String abbreviation;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ResponseUnitData from(EntityUnit entity) {

        ResponseUnitData response = new ResponseUnitData();

        response.setIdUnit(entity.getIdUnit());
        response.setName(entity.getName());
        response.setAbbreviation(entity.getAbbreviation());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());

        return response;
    }

    public String getIdUnit() {
        return idUnit;
    }

    public void setIdUnit(String idUnit) {
        this.idUnit = idUnit;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}