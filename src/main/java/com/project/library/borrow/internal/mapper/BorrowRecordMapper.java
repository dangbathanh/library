package com.project.library.borrow.internal.mapper;

import com.project.library.borrow.internal.dto.response.BorrowRecordResponse;
import com.project.library.borrow.internal.entity.BorrowRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BorrowRecordMapper {

    @Mapping(source = "bookItem.id", target = "bookItemId")
    @Mapping(source = "bookItem.book.title", target = "bookTitle")

    @Mapping(source = "bookItem.barcode", target = "barcode")
    BorrowRecordResponse toResponse(BorrowRecord record);
}
