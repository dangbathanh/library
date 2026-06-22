package com.project.library.core.constant;

import java.util.List;
import java.util.Map;

public enum BorrowStatus {
    BORROWING,
    OVERDUE,
    RETURNED;

    private static final Map<BorrowStatus, List<BorrowStatus>> VALID_TRANSITIONS = Map.of(
            BORROWING, List.of(RETURNED, OVERDUE), // Đang mượn thì chỉ có thể Trả sách đúng hạn hoặc Bị quá hạn
            OVERDUE, List.of(RETURNED),           // Quá hạn rồi thì bước tiếp theo là nộp phạt + Trả sách
            RETURNED, List.of()                    // Phiếu đã đóng, không đi đâu được nữa
    );

    public boolean canTransitionTo(BorrowStatus nextStatus) {
        List<BorrowStatus> validNext = VALID_TRANSITIONS.get(this);
        return validNext != null && validNext.contains(nextStatus);
    }
}