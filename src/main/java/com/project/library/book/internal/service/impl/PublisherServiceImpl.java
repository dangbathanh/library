package com.project.library.book.internal.service.impl;

import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.dto.request.PublisherRequest;
import com.project.library.book.internal.dto.response.PublisherResponse;
import com.project.library.book.internal.entity.Publisher;
import com.project.library.book.internal.repository.PublisherRepository;
import com.project.library.book.internal.service.PublisherService;
import com.project.library.core.constant.SystemConstants;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublisherServiceImpl implements PublisherService {
    private final PublisherRepository publisherRepository;

    @Override
    public PublisherResponse createPublisher(PublisherRequest request) {
        Publisher publisher = Publisher.builder()
                .name(request.name())
                .description(request.description())
                .build();
        Publisher save = publisherRepository.save(publisher);
        return new PublisherResponse(save.getId(), save.getName(), save.getDescription());
    }

    @Override
    @Transactional
    public String resolvePublisherId(AddBookRequest.BookPublisherRequest request) {
        if (request == null) {
            return SystemConstants.SeedData.UNKNOWN_ID.toString();
        }

        if (request.id() != null && !request.id().isBlank()) {
            try {
                UUID publisherUuid = UUID.fromString(request.id());
                if (!publisherRepository.existsById(publisherUuid)) {
                    throw new AppException(ErrorCode.PUBLISHER_NOT_FOUND);
                }
                return request.id();
            } catch (IllegalArgumentException e) {
                throw new AppException(ErrorCode.PUBLISHER_NOT_FOUND);
            }
        }

        if (request.name() != null && !request.name().isBlank()) {
            PublisherRequest standardRequest = new PublisherRequest(
                    request.name().trim(),
                    null
            );
            PublisherResponse response = this.createPublisher(standardRequest);
            return response.id().toString();
        }

        return SystemConstants.SeedData.UNKNOWN_ID.toString();
    }

    @Override
    public List<PublisherResponse> getPublishers(String name) {
        List<Publisher> publishers = publisherRepository.searchByName(name, Limit.of(5));

        return publishers.stream()
                .map(p -> new PublisherResponse(p.getId(), p.getName(), p.getDescription()))
                .toList();
    }

    @Override
    public PublisherResponse getPublisherById(UUID id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PUBLISHER_NOT_FOUND));
        return new PublisherResponse(publisher.getId(), publisher.getName(), publisher.getDescription());
    }

    @Override
    public PublisherResponse getPublisherByName(String name) {
        Publisher publisher = publisherRepository.findByName(name)
                .orElseThrow(() -> new AppException(ErrorCode.PUBLISHER_NOT_FOUND));
        return new PublisherResponse(publisher.getId(), publisher.getName(), publisher.getDescription());
    }

    @Override
    public Optional<PublisherResponse> findPublisherForPreview(String name) {
        return publisherRepository.findByName(name)
                .map(pub -> new PublisherResponse(pub.getId(), pub.getName(), pub.getDescription()));
    }

    @Override
    public PublisherResponse getUnknownPublisher() {
        return publisherRepository.findById(SystemConstants.SeedData.UNKNOWN_ID)
                .map(pub -> new PublisherResponse(pub.getId(), pub.getName(), pub.getDescription()))
                .orElseThrow(() -> new AppException(ErrorCode.PUBLISHER_NOT_FOUND));
    }

    @Override
    public Publisher resolveAndGetPublisher(String publisherName) {
//        if (publisherName == null || publisherName.isBlank()) {
//            throw new AppException(ErrorCode.PUBLISHER_NAME_REQUIRED);
//        }
        return publisherRepository.findByName(publisherName)
                .orElseThrow(() -> new AppException(ErrorCode.PUBLISHER_NOT_FOUND));
    }

    @Override
    public void updatePublisher(UUID id, PublisherRequest request) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PUBLISHER_NOT_FOUND));
        publisher.setName(request.name());
        publisher.setDescription(request.description());
        publisherRepository.save(publisher);
    }

    @Override
    public void deletePublisher(UUID id) {
        if (!publisherRepository.existsById(id)) {
            throw new AppException(ErrorCode.PUBLISHER_NOT_FOUND);
        }
        publisherRepository.deleteById(id);
    }
}
