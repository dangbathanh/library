package com.project.library.book.internal.service;

import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.dto.request.PublisherRequest;
import com.project.library.book.internal.dto.response.PublisherResponse;
import com.project.library.book.internal.entity.Publisher;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PublisherService {
    PublisherResponse createPublisher(PublisherRequest request);
    String resolvePublisherId(AddBookRequest.BookPublisherRequest request);
    List<PublisherResponse> getPublishers(String name);
    PublisherResponse getPublisherById(UUID id);
    PublisherResponse getPublisherByName(String name);
    Optional<PublisherResponse> findPublisherForPreview(String name);
    PublisherResponse getUnknownPublisher();
    Publisher resolveAndGetPublisher(String publisherName);
    void updatePublisher(UUID id, PublisherRequest request);
    void deletePublisher(UUID id);
}
