package com.returnloop.catalog;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.returnloop.catalog.entity.ContainerMaterial;
import com.returnloop.catalog.entity.ContainerType;
import com.returnloop.common.exception.BusinessRuleException;
import com.returnloop.container.ContainerRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContainerTypeServiceTest {

    @Mock
    private ContainerTypeRepository catalogRepo;

    @Mock
    private ContainerRepository stockRepo;

    @InjectMocks
    private ContainerTypeService containerTypeService;

    @Test
    void delete_typeInUse_throwsBusinessRuleException() {
        ContainerType activeType = new ContainerType();
        activeType.setId(5L);
        activeType.setTypeName("Steel Bowl 750ml");
        activeType.setMaterial(ContainerMaterial.STEEL);
        activeType.setBaseDeposit(new BigDecimal("120.00"));
        activeType.setDailyLateFee(new BigDecimal("15.00"));
        activeType.setMaxBorrowDays(7);

        when(catalogRepo.findById(5L)).thenReturn(Optional.of(activeType));
        when(stockRepo.existsByTypeId(5L)).thenReturn(true);

        assertThatThrownBy(() -> containerTypeService.delete(5L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("is in use by containers");

        verify(catalogRepo, never()).delete(activeType);
    }
}
