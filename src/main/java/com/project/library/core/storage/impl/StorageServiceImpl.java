package com.project.library.core.storage.impl;

import com.fasterxml.uuid.Generators;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.core.storage.StorageService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Service
@Slf4j
public class StorageServiceImpl implements StorageService {
    private final MinioClient minioClient;
    private final String bucketName;
    private final String mediaBaseUrl;

    public StorageServiceImpl(
            MinioClient minioClient,
            @Value("${minio.bucket-name}") String bucketName,
            @Value("${app.media-base-url}") String mediaBaseUrl) {
        this.minioClient = minioClient;
        this.bucketName = bucketName;
        this.mediaBaseUrl = (mediaBaseUrl != null && mediaBaseUrl.endsWith("/"))
                ? mediaBaseUrl.substring(0, mediaBaseUrl.length() - 1)
                : mediaBaseUrl;
    }

    @Override
    public String upload(MultipartFile file, String prefixPath) {
        try {
            String extension = getFileExtension(file.getOriginalFilename());
            String targetPath = String.format("%s/%s.%s", prefixPath, Generators.timeBasedEpochGenerator().generate(), extension);

            try (InputStream is = file.getInputStream()) {
                return putObjectToMinio(is, targetPath, file.getSize(), file.getContentType());
            }
        } catch (Exception e) {
            throw new AppException(ErrorCode.STORAGE_UPLOAD_FAILED);
        }
    }

    @Override
    public String upload(byte[] bytes, String prefixPath, String contentType) {
        try {
            String extension = getExtensionFromContentType(contentType);
            String targetPath = String.format("%s/%s.%s", prefixPath, Generators.timeBasedEpochGenerator().generate(), extension);

            try (InputStream is = new ByteArrayInputStream(bytes)) {
                return putObjectToMinio(is, targetPath, (long) bytes.length, contentType);
            }
        } catch (Exception e) {
            log.error("Lỗi thực tế tại Minio khi upload: ", e);
            throw new AppException(ErrorCode.STORAGE_UPLOAD_FAILED);
        }
    }

    @Override
    public String toFullUrl(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) return null;
        String sanitizedPath = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
        return mediaBaseUrl + sanitizedPath;
    }

    private String putObjectToMinio(InputStream stream, String path, Long size, String contentType) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(path)
                        .stream(stream, size, -1)
                        .contentType(contentType)
                        .build()
        );
        return path;
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "jpg";
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    private String getExtensionFromContentType(String contentType) {
        if (contentType == null) return "jpg";
        return switch (contentType.toLowerCase()) {
            case "image/png" -> "png";
            case "image/jpeg" -> "jpeg";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";

            default -> "jpg";
        };
    }
}
