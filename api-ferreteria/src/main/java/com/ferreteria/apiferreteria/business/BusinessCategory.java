
package com.ferreteria.apiferreteria.business;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestCategoryInsert;
import com.ferreteria.apiferreteria.dto.request.RequestCategoryStatusUpdate;
import com.ferreteria.apiferreteria.dto.response.ResponseCategoryData;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.entity.EntityCategory;
import com.ferreteria.apiferreteria.repository.RepositoryCategory;

@Service
public class BusinessCategory {

    private final RepositoryCategory repositoryCategory;

    public BusinessCategory(
            RepositoryCategory repositoryCategory) {

        this.repositoryCategory = repositoryCategory;
    }

    // LISTAR Y BUSCAR CATEGORÍAS

    @Transactional(readOnly = true)
    public List<ResponseCategoryData> getAll(
            String name,
            Boolean status) {

        return repositoryCategory
                .search(name, status)
                .stream()
                .map(ResponseCategoryData::from)
                .toList();
    }

    // CONSULTAR POR ID

    @Transactional(readOnly = true)
    public ResponseCategoryData getById(
            String idCategory) {

        return ResponseCategoryData.from(
            findCategory(idCategory)
        );
    }

    // REGISTRAR CATEGORÍA

    @Transactional
    public ResponseCategoryData insert(
            RequestCategoryInsert request) {

        String name = request.getName().trim();

        if (repositoryCategory.existsByNameIgnoreCase(name)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una categoría con ese nombre."
            );
        }

        EntityCategory category = new EntityCategory();

        category.setIdCategory(
            UUID.randomUUID().toString()
        );

        category.setName(name);
        category.setDescription(normalizeDescription(
            request.getDescription()
        ));
        category.setStatus(true);

        repositoryCategory.save(category);

        return ResponseCategoryData.from(category);
    }

    // ACTUALIZAR CATEGORÍA

    @Transactional
    public ResponseCategoryData update(
            String idCategory,
            RequestCategoryInsert request) {

        EntityCategory category =
                findCategory(idCategory);

        String name = request.getName().trim();

        if (repositoryCategory.existsByNameIgnoreCaseAndIdCategoryNot(
                name, idCategory)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe otra categoría con ese nombre."
            );
        }

        category.setName(name);

        category.setDescription(
            normalizeDescription(request.getDescription())
        );

        repositoryCategory.save(category);

        return ResponseCategoryData.from(category);
    }

    // ACTIVAR / DESACTIVAR CATEGORÍA

    @Transactional
    public ResponseMessage changeStatus(
            String idCategory,
            RequestCategoryStatusUpdate request) {

        EntityCategory category =
                findCategory(idCategory);

        category.setStatus(request.getStatus());

        repositoryCategory.save(category);

        ResponseMessage response = new ResponseMessage();

        response.success();

        response.addMessage(
            Boolean.TRUE.equals(request.getStatus())
                ? "Categoría activada correctamente."
                : "Categoría desactivada correctamente."
        );

        return response;
    }

    // BUSCAR CATEGORÍA

    private EntityCategory findCategory(
            String idCategory) {

        return repositoryCategory.findById(idCategory)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "La categoría solicitada no existe."
                )
            );
    }

    // NORMALIZAR DESCRIPCIÓN

    private String normalizeDescription(
            String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }
}
