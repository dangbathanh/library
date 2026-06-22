package com.project.library.core.constant;

import java.util.UUID;

public final class SystemConstants {
    private SystemConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static final class SeedData {
        public static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    }
}
