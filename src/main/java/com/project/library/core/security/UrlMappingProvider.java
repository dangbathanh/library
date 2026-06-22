package com.project.library.core.security;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class UrlMappingProvider {
    public record PatternMapping(PathPattern pattern, String permission) {}
    private final Map<String, List<PatternMapping>> allowedMappings = new HashMap<>();
    private final PathPatternParser patternParser = new PathPatternParser();

    @PostConstruct
    public void init() {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("permission-mapping.properties")) {
            if (input == null) {
                throw new IllegalArgumentException("Không tìm thấy file permission-mapping.properties trong resources");
            }
            try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            properties.forEach((key, value) -> {
                String[] parts = key.toString().trim().split("_", 2);
                if (parts.length == 2) {
                    String method = parts[0].toUpperCase();
                    String configUrlPattern = parts[1];
                    String permission = value.toString().trim();
                    PathPattern pathPattern = patternParser.parse(configUrlPattern);
                    PatternMapping mapping = new PatternMapping(pathPattern, permission);
                    allowedMappings.computeIfAbsent(method, k -> new ArrayList<>()).add(mapping);
                }
            });
            allowedMappings.forEach((method, list) -> list.sort((m1, m2) ->
                    PathPattern.SPECIFICITY_COMPARATOR.compare(m1.pattern(), m2.pattern())
            ));
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi đọc file cấu hình phân quyền permission-mapping.properties", e);
        }
    }

    public String getRequiredPermissionForRequest(HttpServletRequest request) {
        String method = request.getMethod().toUpperCase();
        String path = request.getRequestURI();
        List<PatternMapping> mappings = allowedMappings.get(method);
        if (mappings == null) return null;
        PathContainer pathContainer = PathContainer.parsePath(path);
        for (PatternMapping mapping : mappings) {
            if (mapping.pattern().matches(pathContainer)) {
                return mapping.permission();
            }
        }
        return null;
    }
}