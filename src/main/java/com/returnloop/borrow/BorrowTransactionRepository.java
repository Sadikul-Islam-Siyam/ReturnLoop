package com.returnloop.borrow;

import com.returnloop.borrow.entity.BorrowStatus;
import com.returnloop.borrow.entity.BorrowTransaction;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BorrowTransactionRepository extends JpaRepository<BorrowTransaction, Long> {

    Optional<BorrowTransaction> findByContainerIdAndStatus(Long containerId, BorrowStatus status);

    List<BorrowTransaction> findByBuyerIdAndStatusInOrderByBorrowedAtDesc(Long buyerId, Collection<BorrowStatus> statuses);

    List<BorrowTransaction> findByIssuedByPartnerIdOrReturnedToPartnerIdOrderByBorrowedAtDesc(
            Long issuedByPartnerId, Long returnedToPartnerId);

    List<BorrowTransaction> findAllByOrderByBorrowedAtDesc();

    @Query("select coalesce(sum(b.depositAmount), 0) from BorrowTransaction b where b.buyer.id = :buyerId and b.status in :statuses")
    BigDecimal sumDepositByBuyerAndStatusIn(@Param("buyerId") Long buyerId,
                                            @Param("statuses") Collection<BorrowStatus> statuses);
}
