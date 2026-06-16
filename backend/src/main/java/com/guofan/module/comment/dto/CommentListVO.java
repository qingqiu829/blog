package com.guofan.module.comment.dto;

import lombok.Data;

import java.util.Date;

@Data
public class CommentListVO {
    private Long id;
    private Long articleId;
    private Long userId;
    private String userName;
    private String content;
    private Date createdTime;
}
