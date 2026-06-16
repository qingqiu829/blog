package com.guofan.module.comment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guofan.module.comment.dto.CommentListVO;
import com.guofan.module.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("select comment.*, user.username from comment" +
            " left join user on comment.user_id = user.id" +
            " where comment.article_id = #{articleId}" +
            " order by comment.created_time asc")
    List<CommentListVO> selectByArticleIdList(Long articleId);
}
