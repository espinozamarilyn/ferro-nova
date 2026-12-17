package com.ferreteria.apiferreteria.business;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestUnitInsert;
import com.ferreteria.apiferreteria.dto.response.ResponseUnitData;
import com.ferreteria.apiferreteria.entity.EntityUnit;
import com.ferreteria.apiferreteria.repository.RepositoryUnit;

@Service
@Transactional
public class BusinessUnit {

    private final RepositoryUnit repositoryUnit;

    public BusinessUnit(RepositoryUnit repositoryUnit) {
        this.repositoryUnit = repositoryUnit;
    }

    @Transactional(readOnly = true)
    public List<ResponseUnitData> getAll(
            String name,
            String abbreviation) {

        return repositoryUnit.search(name, abbreviation)
                .stream()
                .map(ResponseUnitData::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseUnitData getById(String idUnit) {

        EntityUnit entity = findUnit(idUnit);

        return ResponseUnitData.from(entity);
    }

    public ResponseUnitData insert(RequestUnitInsert request) {

        String abbreviation = request.getAbbreviation().trim();

        validateAbbreviation(abbreviation);

        EntityUnit entity = new EntityUnit();

        entity.setIdUnit(UUID.randomUUID().toString());
        entity.setName(request.getName().trim());
        entity.setAbbreviation(abbreviation.toUpperCase());

        return ResponseUnitData.from(repositoryUnit.save(entity));
    }

    public ResponseUnitData update(
            String idUnit,
            RequestUnitInsert request) {

        EntityUnit entity = findUnit(idUnit);

        String abbreviation = request.getAbbreviation().trim();

        if (repositoryUnit.existsByAbbreviationIgnoreCaseAndIdUnitNot(
                abbreviation, idUnit)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una unidad con esa abreviatura"
            );
        }

        entity.setName(request.getName().trim());
        entity.setAbbreviation(abbreviation.toUpperCase());

        return ResponseUnitData.from(repositoryUnit.save(entity));
    }

    private void validateAbbreviation(String abbreviation) {

        if (repositoryUnit.existsByAbbreviationIgnoreCase(abbreviation)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una unidad con esa abreviatura"
            );
        }
    }

    private EntityUnit findUnit(String idUnit) {

        return repositoryUnit.findById(idUnit)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Unidad no encontrada"
                ));
    }
}