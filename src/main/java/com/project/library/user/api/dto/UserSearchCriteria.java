package com.project.library.user.api.dto;

import java.time.LocalDate;
import java.util.Set;

public record UserSearchCriteria(
        String keyword,
        Set<String> roles,
        LocalDate fromDate,
        LocalDate toDate
) {
}
