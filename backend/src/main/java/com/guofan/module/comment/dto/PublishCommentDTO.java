package com.guofan.module.comment.dto;

import lombok.Data;

import java.util.Date;

@Data
public class PublishCommentDTO {

    private Long id;
    private String userName;
    private String content;
    private Date createdTime;
}
