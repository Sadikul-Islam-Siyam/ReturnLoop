package com.returnloop.catalog;

import com.returnloop.catalog.dto.ContainerTypeRequest;
import com.returnloop.catalog.dto.ContainerTypeResponse;
import com.returnloop.catalog.entity.ContainerType;
import com.returnloop.common.exception.BusinessRuleException;
import com.returnloop.common.exception.DuplicateResourceException;
import com.returnloop.common.exception.ResourceNotFoundException;
import com.returnloop.common.util.Money;
import com.returnloop.container.ContainerRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ReturnLoop catalogue management for reusable container specifications.
 */
@Service
@Transactional
public class ContainerTypeService {

    private final ContainerTypeRepository catalogRepo;
    private final ContainerRepository stockRepo;

    public ContainerTypeService(ContainerTypeRepository catalogRepo,
                                ContainerRepository stockRepo) {
        this.catalogRepo = catalogRepo;
        this.stockRepo = stockRepo;
    }

    public ContainerTypeResponse create(ContainerTypeRequest input) {
        String cleanName = input.typeName().trim();
        if (catalogRepo.existsByTypeNameIgnoreCase(cleanName)) {
            throw new DuplicateResourceException("Container type already exists: " + cleanName);
        }
        ContainerType entity = new ContainerType();
        populateEntity(entity, input, cleanName);
        return toDto(catalogRepo.save(entity));
    }

    @Transactional(readOnly = true)
    public List<ContainerTypeResponse> findAll() {
        return catalogRepo.findAll(Sort.by(Sort.Direction.ASC, "typeName"))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContainerTypeResponse findById(Long typeId) {
        return toDto(loadType(typeId));
    }

    public ContainerTypeResponse update(Long typeId, ContainerTypeRequest input) {
        ContainerType entity = loadType(typeId);
        String cleanName = input.typeName().trim();
        if (!entity.getTypeName().equalsIgnoreCase(cleanName)
                && catalogRepo.existsByTypeNameIgnoreCase(cleanName)) {
            throw new DuplicateResourceException("Container type already exists: " + cleanName);
        }
        populateEntity(entity, input, cleanName);
        return toDto(catalogRepo.save(entity));
    }

    public void delete(Long typeId) {
        ContainerType entity = loadType(typeId);
        if (stockRepo.existsByTypeId(typeId)) {
            throw new BusinessRuleException("Container type " + entity.getTypeName() + " is in use by containers");
        }
        catalogRepo.delete(entity);
    }

    private ContainerType loadType(Long typeId) {
        return catalogRepo.findById(typeId)
                .orElseThrow(() -> new ResourceNotFoundException("Container type not found: " + typeId));
    }

    private void populateEntity(ContainerType target, ContainerTypeRequest input, String cleanName) {
        target.setTypeName(cleanName);
        target.setMaterial(input.material());
        target.setBaseDeposit(Money.of(input.baseDeposit()));
        target.setDailyLateFee(Money.of(input.dailyLateFee()));
        target.setMaxBorrowDays(input.maxBorrowDays());
    }

    private ContainerTypeResponse toDto(ContainerType entity) {
        return new ContainerTypeResponse(
                entity.getId(),
                entity.getTypeName(),
                entity.getMaterial(),
                Money.of(entity.getBaseDeposit()),
                Money.of(entity.getDailyLateFee()),
                entity.getMaxBorrowDays()
        );
    }
}
