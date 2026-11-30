package com.returnloop.wallet;

import com.returnloop.borrow.entity.BorrowTransaction;
import com.returnloop.wallet.dto.LedgerEntryResponse;
import com.returnloop.wallet.dto.WalletBalanceResponse;
import com.returnloop.wallet.entity.WalletLedger;
import java.math.BigDecimal;
import java.util.List;

public interface WalletLedgerService {

    BigDecimal getBalance(Long userId);

    WalletBalanceResponse getBalanceSummary(Long userId);

    LedgerEntryResponse topUp(Long userId, BigDecimal amount);

    WalletLedger lockEscrow(Long userId, BigDecimal amount, BorrowTransaction borrow);

    WalletLedger refund(Long userId, BigDecimal amount, BorrowTransaction borrow);

    WalletLedger recordPenalty(Long userId, BigDecimal amount, BorrowTransaction borrow);

    List<LedgerEntryResponse> getTransactions(Long userId);
}
