package com.guofan.module.article.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
public class PublishArticleDTO {
    private String title;
    private String content;
    private String category;
    private Integer status;
}
