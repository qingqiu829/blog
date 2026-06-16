package com.guofan.module.article.dto;

import lombok.Data;

import java.util.List;

@Data
public class ArticleListVO {
    private Integer total;
    private String[] categories = {"后端", "前端", "数据库", "中间件", "随笔"};
    private List<ArticleVO> list;
}
