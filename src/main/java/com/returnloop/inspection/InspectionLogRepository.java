package com.returnloop.inspection;

import com.returnloop.inspection.entity.InspectionLog;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InspectionLogRepository extends JpaRepository<InspectionLog, Long> {

    Optional<InspectionLog> findByBorrowId(Long borrowId);

    boolean existsByBorrowId(Long borrowId);
}
