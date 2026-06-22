package com.project.library.book.internal.service.impl;

import com.project.library.book.api.googlebookdto.GoogleBookApiResult;
import com.project.library.book.internal.client.GoogleBookClient;
import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.dto.request.UpdateBookRequest;
import com.project.library.book.internal.dto.response.*;
import com.project.library.book.internal.entity.*;
import com.project.library.book.internal.mapper.BookMapper;
import com.project.library.book.internal.repository.BookRepository;
import com.project.library.book.internal.service.*;
import com.project.library.core.constant.StorageConstants;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.core.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final GoogleBookClient googleBookClient;
    private final AuthorService authorService;
    private final PublisherService publisherService;
    private final BookRepository bookRepository;
    private final StorageService storageService;
    private final RestTemplate googleBookRestTemplate;
    private final CategoryService categoryService;
    private final BookMapper bookMapper;
    private final BookItemService bookItemService;


    @Override
    public BookPreviewResponse previewBook(String isbn) {
        GoogleBookApiResult.GoogleBookItem googleBook = googleBookClient.fetchBookByIsbn(isbn)
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));
        var volumeInfo = googleBook.volumeInfo();
        PublisherResponse publisherResponse = null;
        if (volumeInfo.publisher() != null && !volumeInfo.publisher().isBlank()) {
            publisherResponse = publisherService.findPublisherForPreview(volumeInfo.publisher())
                    .orElseGet(() -> new PublisherResponse(null, volumeInfo.publisher(), ""));
        } else {
            publisherResponse = publisherService.getUnknownPublisher();
        }

        List<AuthorResponse> authorsResponse;
        if (volumeInfo.authors() != null) {
            authorsResponse = volumeInfo.authors().stream()
                    .map(authorName -> authorService.findAuthorForPreview(authorName)
                            .orElseGet(() -> new AuthorResponse(null, authorName, ""))
                    )
                    .toList();
        } else {
            authorsResponse = List.of(authorService.getUnknownAuthor());
        }

        return BookPreviewResponse.builder()
                .googleBookId(googleBook.id())
                .isbn(isbn)
                .title(volumeInfo.title())
                .description(volumeInfo.description())
                .pageCount(volumeInfo.pageCount())
                .printType(volumeInfo.printType())
                .language(volumeInfo.language())
                .publishDate(volumeInfo.publishedDate())
                .coverUrl(volumeInfo.imageLinks() != null ? volumeInfo.imageLinks().thumbnail() : null)
                .publisher(publisherResponse)
                .authors(authorsResponse)
                .build();
    }

    @Override
    @Transactional
    public AddBookResponse createBook(AddBookRequest request, MultipartFile coverFile) {
        String coverPath = this.resolveAndUploadCover(request.coverUrl(), coverFile);
        String publisherId = publisherService.resolvePublisherId(request.publisher());
        List<String> authorIds = authorService.resolveAuthorIds(request.authors());
        List<UUID> categoryIds = categoryService.resolveCategoryIds(request.categoryIds());

        Book book = bookMapper.toEntity(request, coverPath, publisherId, authorIds, categoryIds);
        Book savedBook = bookRepository.save(book);
        List<String> generatedBarcodes = bookItemService.createBookItems(savedBook, request.quantity());
        return new AddBookResponse(
                savedBook.getId(),
                savedBook.getTitle(),
                generatedBarcodes
        );
    }

    @Override
    public BookDetailResponse getBookDetail(UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));

        List<BookItem> bookItems = bookItemService.getBookItemsByBookId(bookId);
        List<BookItemResponse> itemResponses = bookItems.stream()
                .map(item -> new BookItemResponse(
                        item.getBarcode(),
                        item.getStatus()
                ))
                .toList();

        return new BookDetailResponse(
                book.getId(),
                book.getTitle(),
                book.getCoverUrl(),
                book.getPublisher().getName(),
                itemResponses
        );
    }

    @Override
    public ClientBookDetailResponse getClientBookDetail(UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));
        List<BookItem> bookItems = bookItemService.getBookItemsByBookId(bookId);
        long totalQuantity = bookItems.size();
        long availableQuantity = bookItems.stream()
                .filter(item -> "AVAILABLE".equalsIgnoreCase(item.getStatus()))
                .count();
        return new ClientBookDetailResponse(
                book.getId(),
                book.getTitle(),
                book.getCoverUrl(),
                book.getPublisher().getName(),
                totalQuantity,
                availableQuantity
        );
    }

    @Override
    @Transactional
    public void updateBook(UUID bookId, UpdateBookRequest request, MultipartFile coverFile) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));
        book.setTitle(request.title());
        if (coverFile != null && !coverFile.isEmpty()) {
            String newCoverUrl = this.resolveAndUploadCover(null, coverFile);
            book.setCoverUrl(newCoverUrl);
        }
        Publisher newPublisher = publisherService.resolveAndGetPublisher(request.publisherName());
        book.setPublisher(newPublisher);

        List<Author> newAuthors = authorService.resolveAndGetAuthors(request.authors());
        book.getAuthors().clear();
        book.getAuthors().addAll(newAuthors);

        List<Category> newCategories = categoryService.getByIds(request.categoryIds());
        book.getCategories().clear();
        book.getCategories().addAll(newCategories);
        bookRepository.save(book);
    }

    private String resolveAndUploadCover(String coverUrl, MultipartFile coverFile) {
        if (coverFile != null && !coverFile.isEmpty()) {
            return storageService.upload(coverFile, StorageConstants.BOOK_COVER);
        }
        if (coverUrl != null && !coverUrl.isBlank()) {
            try {
                ResponseEntity<byte[]> response = googleBookRestTemplate.getForEntity(coverUrl, byte[].class);
                byte[] imageBytes = response.getBody();
                String contentType = response.getHeaders().getFirst("Content-Type");

                if (imageBytes != null && imageBytes.length > 0) {
                    return storageService.upload(imageBytes, StorageConstants.BOOK_COVER, contentType);
                }
            } catch (Exception e) {
                log.error("Không thể tự động crawl ảnh từ link ngoài: {}. Lỗi: {}. Hệ thống tự động chuyển sang ảnh mặc định.",
                        coverUrl, e.getMessage());
            }
        }
        return StorageConstants.DEFAULT_BOOK_COVER_PATH;
    }
}
