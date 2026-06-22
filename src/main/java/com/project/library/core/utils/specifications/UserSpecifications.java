package com.project.library.core.utils.specifications;

import com.project.library.user.internal.entity.Role;
import com.project.library.user.internal.entity.User;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

public class UserSpecifications {
    public static Specification<User> hasKeyword(String keyword) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(keyword)) {
                return criteriaBuilder.conjunction();
            }
            String likeKeyword = "%" + keyword.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("libraryCardNumber")), likeKeyword),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), likeKeyword),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), likeKeyword),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), likeKeyword),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("phoneNumber")), likeKeyword),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("identityNumber")), likeKeyword)
            );
        };
    }

    public static Specification<User> hasRoles(Set<String> roles) {
        return (root, query, criteriaBuilder) -> {
            if (CollectionUtils.isEmpty(roles)) return criteriaBuilder.conjunction();
            Set<String> formattedUpperCaseRoles = roles.stream()
                    .filter(StringUtils::hasText)
                    .map(r -> r.trim().toUpperCase())
                    .collect(Collectors.toSet());

            if (formattedUpperCaseRoles.isEmpty()) return criteriaBuilder.conjunction();
            Join<User, Role> roleJoin = root.join("roles");
            return roleJoin.get("code").in(formattedUpperCaseRoles);
        };
    }

    public static Specification<User> createdBetween(LocalDate fromDate, LocalDate toDate) {
        return (root, query, cb) -> {
            if (fromDate == null && toDate == null) return cb.conjunction();

            LocalDateTime startDateTime = (fromDate != null)
                    ? fromDate.atStartOfDay()
                    : LocalDateTime.of(1970, 1, 1, 0, 0);

            LocalDateTime endDateTime = (toDate != null)
                    ? toDate.atTime(LocalTime.MAX)
                    : LocalDateTime.now();

            return cb.between(root.get("createdAt"), startDateTime, endDateTime);
        };
    }

}
