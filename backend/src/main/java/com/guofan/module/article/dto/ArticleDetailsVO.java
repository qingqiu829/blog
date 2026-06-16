package com.guofan.module.article.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ArticleDetailsVO {
    private Long id;
    private String title;
    private String content;
    private Long authorId;
    private String authorName;
    private String category;
    private Integer status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Date createdTime;
    private Boolean liked;
}
