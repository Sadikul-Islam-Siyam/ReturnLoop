package com.returnloop.borrow;

import com.returnloop.borrow.dto.*;
import com.returnloop.borrow.entity.BorrowStatus;
import com.returnloop.security.UserPrincipal;
import java.util.List;

public interface BorrowService {

    BorrowResponse issue(IssueRequest request, Long sellerUserId);

    BorrowResponse returnContainer(ReturnRequest request, Long sellerUserId);

    List<BorrowResponse> myActive(Long buyerUserId);

    List<BorrowResponse> history(UserPrincipal actor, BorrowStatus status);

    BorrowResponse findById(Long id, UserPrincipal actor);
}
