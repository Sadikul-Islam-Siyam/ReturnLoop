package com.returnloop.wallet;

import com.returnloop.wallet.entity.WalletLedger;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletLedgerRepository extends JpaRepository<WalletLedger, Long> {

    Optional<WalletLedger> findTopByUserIdOrderByIdDesc(Long userId);

    List<WalletLedger> findByUserIdOrderByIdDesc(Long userId);
}
