
package com.ferreteria.apiferreteria.business;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestBrandInsert;
import com.ferreteria.apiferreteria.dto.request.RequestBrandStatusUpdate;
import com.ferreteria.apiferreteria.dto.response.ResponseBrandData;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.entity.EntityBrand;
import com.ferreteria.apiferreteria.repository.RepositoryBrand;

@Service
public class BusinessBrand {

    private final RepositoryBrand repositoryBrand;

    public BusinessBrand(RepositoryBrand repositoryBrand) {
        this.repositoryBrand = repositoryBrand;
    }

    @Transactional(readOnly = true)
    public List<ResponseBrandData> getAll(
            String name,
            Boolean status) {

        return repositoryBrand.search(name, status)
                .stream()
                .map(ResponseBrandData::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseBrandData getById(String idBrand) {
        return ResponseBrandData.from(findBrand(idBrand));
    }

    @Transactional
    public ResponseBrandData insert(RequestBrandInsert request) {

        String name = request.getName().trim();

        if (repositoryBrand.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una marca con ese nombre."
            );
        }

        EntityBrand brand = new EntityBrand();

        brand.setIdBrand(UUID.randomUUID().toString());
        brand.setName(name);
        brand.setStatus(true);

        repositoryBrand.save(brand);

        return ResponseBrandData.from(brand);
    }

    @Transactional
    public ResponseBrandData update(
            String idBrand,
            RequestBrandInsert request) {

        EntityBrand brand = findBrand(idBrand);
        String name = request.getName().trim();

        if (repositoryBrand.existsByNameIgnoreCaseAndIdBrandNot(
                name, idBrand)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe otra marca con ese nombre."
            );
        }

        brand.setName(name);

        repositoryBrand.save(brand);

        return ResponseBrandData.from(brand);
    }

    @Transactional
    public ResponseMessage changeStatus(
            String idBrand,
            RequestBrandStatusUpdate request) {

        EntityBrand brand = findBrand(idBrand);

        brand.setStatus(request.getStatus());
        repositoryBrand.save(brand);

        ResponseMessage response = new ResponseMessage();
        response.success();

        response.addMessage(
            Boolean.TRUE.equals(request.getStatus())
                ? "Marca activada correctamente."
                : "Marca desactivada correctamente."
        );

        return response;
    }

    private EntityBrand findBrand(String idBrand) {

        return repositoryBrand.findById(idBrand)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "La marca solicitada no existe."
                )
            );
    }
}
