package com.project.library.core.storage;

import org.mapstruct.Named;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    String upload(MultipartFile file, String prefixPath);
    String upload(byte[] bytes, String prefixPath, String contentType);
    @Named("toFullUrl")
    String toFullUrl(String relativePath);
}
