package com.project.library.core.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RoleEnum {
    ADMIN("ADMIN"),
    MANAGER("MANAGER"),
    LIBRARIAN("LIBRARIAN"),
    USER("USER");

    private final String value;

}
