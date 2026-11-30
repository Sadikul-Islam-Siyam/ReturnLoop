package com.returnloop.catalog;

import com.returnloop.catalog.entity.ContainerType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContainerTypeRepository extends JpaRepository<ContainerType, Long> {

    boolean existsByTypeNameIgnoreCase(String typeName);
}
