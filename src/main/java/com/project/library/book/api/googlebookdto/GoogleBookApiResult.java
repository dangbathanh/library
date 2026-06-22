package com.project.library.book.api.googlebookdto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GoogleBookApiResult(
    List<GoogleBookItem> items
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GoogleBookItem(String id, VolumeInfo volumeInfo) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VolumeInfo(
            String title,
            List<String> authors,
            String publisher,
            String publishedDate,
            String description,
            Integer pageCount,
            String printType,
            String language,
            ImageLinks imageLinks,
            List<IndustryIdentifier> industryIdentifiers
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ImageLinks(String thumbnail) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record IndustryIdentifier(String type, String identifier) {}

}
