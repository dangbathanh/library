package com.project.library.core.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionEnum {
    VIEW_BOOK("VIEW_BOOK"),
    CREATE_BOOK("CREATE_BOOK");

    private final String value;
}
