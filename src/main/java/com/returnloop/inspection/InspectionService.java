package com.returnloop.inspection;

import com.returnloop.inspection.dto.InspectionRequest;
import com.returnloop.inspection.dto.InspectionResponse;
import com.returnloop.security.UserPrincipal;

public interface InspectionService {

    InspectionResponse inspect(InspectionRequest request, UserPrincipal inspector);

    InspectionResponse findByBorrowId(Long borrowId);
}
