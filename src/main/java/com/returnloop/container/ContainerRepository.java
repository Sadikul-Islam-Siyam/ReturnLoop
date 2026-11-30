package com.returnloop.container;

import com.returnloop.container.entity.Container;
import com.returnloop.container.entity.ContainerStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContainerRepository extends JpaRepository<Container, Long> {

    Optional<Container> findByQrCodeUuid(UUID qrCodeUuid);

    List<Container> findByStatus(ContainerStatus status);

    List<Container> findByCurrentPartnerId(Long currentPartnerId);

    boolean existsByTypeId(Long typeId);
}
