package com.project.library.core.constant;

import java.util.List;
import java.util.Map;

public enum BookItemStatus {
    AVAILABLE,  // Sách sẵn sàng trên giá
    BORROWED,   // Sách đã được mang đi
    DAMAGED,    // Sách đang bị hỏng (chờ sửa hoặc kiểm tra)
    LOST,       // Sách đang bị báo mất
    DISPOSED;   // Sách đã bị thanh lý/hủy hẳn khỏi kho (Trạng thái cuối)

    private static final Map<BookItemStatus, List<BookItemStatus>> VALID_TRANSITIONS = Map.of(
            AVAILABLE, List.of(BORROWED, DAMAGED, DISPOSED),
            BORROWED, List.of(AVAILABLE, DAMAGED, LOST), // Trả ngon/hỏng nhẹ, Trả hỏng nặng, Báo mất
            DAMAGED, List.of(AVAILABLE, DISPOSED), // Sửa xong, Không sửa được -> Hủy
            LOST, List.of(AVAILABLE, DISPOSED), // Tìm lại được, Không tìm được -> Hủy
            DISPOSED, List.of() // Trạng thái cuối, đóng băng hoàn toàn
    );

    public boolean canTransitionTo(BookItemStatus nextStatus) {
        List<BookItemStatus> validNext = VALID_TRANSITIONS.get(this);
        return validNext != null && validNext.contains(nextStatus);
    }
}