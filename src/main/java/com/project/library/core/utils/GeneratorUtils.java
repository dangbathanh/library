package com.project.library.core.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public class GeneratorUtils {
    private static final DateTimeFormatter CARD_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    private static final String CARD_PREFIX = "LIB";

    public static String generateLibraryCardNumber() {
        String timestamp = LocalDateTime.now().format(CARD_DATE_FORMATTER);
        int randomSuffix = ThreadLocalRandom.current().nextInt(100, 1000);
        return CARD_PREFIX + timestamp + randomSuffix;
    }

}
