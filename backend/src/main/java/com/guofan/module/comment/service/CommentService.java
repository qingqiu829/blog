package com.guofan.module.comment.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.guofan.common.Result;
import com.guofan.common.UserContext;
import com.guofan.intercepter.LoginInterceptor;
import com.guofan.module.article.entity.Article;
import com.guofan.module.article.mapper.ArticleMapper;
import com.guofan.module.comment.dto.CommentDTO;
import com.guofan.module.comment.dto.CommentListVO;
import com.guofan.module.comment.dto.CommentVO;
import com.guofan.module.comment.entity.Comment;
import com.guofan.module.comment.entity.CommentEvent;
import com.guofan.module.comment.mapper.CommentMapper;
import com.guofan.module.user.entity.User;
import com.guofan.module.user.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class CommentService {
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    public Result getComments(Long id) {
        if (id == null) {
            return Result.fail(Result.PARAMETER_ERROR, "没有该文章");
        }
        List<CommentListVO> commentListVOS = commentMapper.selectByArticleIdList(id);
        log.info("读取评论成功");
        return Result.success(commentListVOS);
    }


    @Transactional(rollbackFor = Exception.class)
    public Result publishComment(Long id, CommentDTO commentDTO) {
        if (commentDTO == null || id == null) {
            return Result.fail(Result.PARAMETER_ERROR, "文章或评论为空");
        }

        Comment comment = new Comment();
        comment.setArticleId(id);
        comment.setUserId(UserContext.getUserId());
        comment.setContent(commentDTO.getContent());
        comment.setCreatedTime(new Date());
        commentMapper.insert(comment);
        articleMapper.update(null, new UpdateWrapper<Article>()
                .eq("id", id)
                .setSql("comment_count =comment_count + 1"));


        CommentVO commentVO = new CommentVO();
        BeanUtils.copyProperties(comment, commentVO);
        String username = userMapper.selectById(UserContext.getUserId()).getUsername();
        commentVO.setUserName(username);
        //TODO 异步通知


        Article article = articleMapper.selectById(id);

        CommentEvent commentEvent = new CommentEvent();
        commentEvent.setAuthorId(article.getAuthorId());
        commentEvent.setContent(commentDTO.getContent());
        rocketMQTemplate.asyncSend("comment-notify-topic", commentEvent, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.info("消息发送成功：{}", sendResult);
            }

            @Override
            public void onException(Throwable throwable) {
                log.error("消息发送失败", throwable);
            }
        });


        log.info("评论发布成功");
        return Result.success(commentVO);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result deleteComment(Long id) {
        if (id == null) {
            return Result.fail(Result.PARAMETER_ERROR, "没有该文章");
        }

        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            return Result.fail(Result.PARAMETER_ERROR, "评论不存在");
        }
        User currentUser = userMapper.selectById(UserContext.getUserId());
        if (!comment.getUserId().equals(currentUser.getId()) && currentUser.getRole() != 1) {
            return Result.fail(Result.NO_PERMISSION, "无权限");
        }
        commentMapper.deleteById(comment);
        articleMapper.update(null, new UpdateWrapper<Article>()
                .eq("id", comment.getArticleId())
                .setSql("comment_count = comment_count -1"));

        return Result.success();
    }
}
