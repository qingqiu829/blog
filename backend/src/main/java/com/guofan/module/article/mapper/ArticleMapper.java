package com.guofan.module.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guofan.module.article.dto.ArticleVO;
import com.guofan.module.article.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {


    @Select("select article.*, user.username as author_name from article" +
            " left join user on article.author_id = user.id" +
            " where article.status = 1 and (#{category} is null or article.category = #{category})" +
            " order by article.created_time desc")
    List<ArticleVO> queryByCategory(@Param("category") String category);

}
