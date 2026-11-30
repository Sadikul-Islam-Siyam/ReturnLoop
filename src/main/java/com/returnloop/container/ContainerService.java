package com.returnloop.container;

import com.returnloop.container.dto.*;
import com.returnloop.container.entity.Container;
import com.returnloop.container.entity.ContainerStatus;
import com.returnloop.inspection.entity.ConditionStatus;
import com.returnloop.partner.entity.Partner;
import com.returnloop.security.UserPrincipal;
import java.util.List;
import java.util.UUID;

public interface ContainerService {

    // ---- CRUD used by ContainerController ----
    ContainerResponse create(ContainerCreateRequest request);
    List<ContainerResponse> findAll(ContainerStatus status, Long partnerId);
    ContainerResponse findById(Long id);
    ContainerResponse findByQrUuid(UUID qrUuid);
    ContainerResponse update(Long id, ContainerUpdateRequest request);
    ContainerResponse applyConditionAction(Long id, ConditionAction action, UserPrincipal actor);
    void retire(Long id);
    byte[] qrImage(Long id);

    // ---- Lifecycle contract used by BorrowServiceImpl (Rupam) and InspectionServiceImpl (Sami) ----
    Container getEntityByQrUuid(UUID qrUuid);
    Container markBorrowed(Long containerId);
    Container markReturned(Long containerId, Partner returnPartner);
    Container applyInspection(Long containerId, ConditionStatus condition);
}
