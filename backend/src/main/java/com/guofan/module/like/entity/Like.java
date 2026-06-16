package com.guofan.module.like.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("article_like")
public class Like {
    private Long Id;
    private Long articleId;
    private Long userId;
    private Date createdTime;

}
