package com.project.library.user.internal.service;

import com.project.library.user.internal.repository.RoleRepository;
import lombok.RequiredArgsConstructor;

//@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    // private final RedisTemplate redisTemplate; // Tương lai sẽ Inject vào đây

//    @Transactional
//    public void updateRolePermissions(String roles, Set<UUID> permissionIds) {
        // Logic tìm Role, cập nhật lại bảng liên kết nhiều-nhiều dưới DB...

        // =========================================================================
        // TƯƠNG LAI DÙNG REDIS:
        // Dữ liệu dưới DB đã đổi, ta phải xóa bỏ key cũ trên Redis để request tiếp theo
        // của User tự động xuống DB nạp lại dữ liệu mới (Cache Eviction).
        // String cacheKey = "cache:role:permissions:" + roles;
        // redisTemplate.delete(cacheKey);
        // =========================================================================
 //   }
}
