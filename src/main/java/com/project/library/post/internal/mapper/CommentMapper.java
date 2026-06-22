package com.project.library.post.internal.mapper;

import com.project.library.post.internal.dto.response.CommentResponse;
import com.project.library.post.internal.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {
    @Mapping(target = "content", expression = "java(comment.isDeleted() ? \"Bình luận này đã bị xóa.\" : comment.getContent())")
    @Mapping(target = "userId", expression = "java(comment.isDeleted() ? null : comment.getUserId())")
    CommentResponse toResponse(Comment comment);
}
