package com.guofan.module.comment.entity;

import lombok.Data;

@Data
public class CommentEvent {
    private Long authorId;
    private String content;
}
