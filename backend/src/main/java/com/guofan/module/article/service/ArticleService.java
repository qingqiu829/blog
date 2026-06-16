package com.guofan.module.article.service;



import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.guofan.common.Result;
import com.guofan.common.UserContext;
import com.guofan.intercepter.LoginInterceptor;
import com.guofan.module.article.dto.*;
import com.guofan.module.article.entity.Article;
import com.guofan.module.article.mapper.ArticleMapper;
import com.guofan.module.comment.entity.Comment;
import com.guofan.module.comment.mapper.CommentMapper;
import com.guofan.module.like.entity.Like;
import com.guofan.module.like.mapper.LikeMapper;
import com.guofan.module.user.entity.User;
import com.guofan.module.user.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ArticleService {
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private LikeMapper likeMapper;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private RedisTemplate redisTemplate;

    public Result articleList(String category) {

        ArticleListVO articleListVO = new ArticleListVO();
        List<ArticleVO> list = articleMapper.queryByCategory(category);
        articleListVO.setTotal(list.size());
        articleListVO.setList(articleMapper.queryByCategory(category));
        log.info("文章查询成功");
        return Result.success(articleListVO);
    }

    public Result publishArticle(PublishArticleDTO publishArticleDTO) {
        if (publishArticleDTO == null) {
            log.info("文章为空");
            return Result.fail(Result.PARAMETER_ERROR, "文章保存失败");
        }

        Article article = new Article();
        article.setTitle(publishArticleDTO.getTitle());
        article.setContent(publishArticleDTO.getContent());
        article.setCategory(publishArticleDTO.getCategory());
        article.setStatus(publishArticleDTO.getStatus());
        article.setAuthorId(UserContext.getUserId());

        article.setCreatedTime(new Date());
        articleMapper.insert(article);

        log.info("文章《{}》插入成功", publishArticleDTO.getTitle());
        return Result.success(Map.of("id", article.getId()));
    }


    public Result articleDetails(Long id) {
        if (id == null) {
            return Result.fail(Result.PARAMETER_ERROR, "没有该文章");
        }
        String detailsCacheKey ="article:detail:" + id;
        ArticleDetailsVO articleDetailsVO = (ArticleDetailsVO) redisTemplate.opsForValue().get(detailsCacheKey);

        // 无缓存
        if (articleDetailsVO == null) {
            Article article = articleMapper.selectById(id);
            if (article == null) {
                return Result.fail(Result.PARAMETER_ERROR, "没有该文章");
            }
            articleDetailsVO = new ArticleDetailsVO();
            BeanUtils.copyProperties(article,articleDetailsVO);
            articleDetailsVO.setAuthorName(userMapper.selectById(article.getAuthorId()).getUsername());

            redisTemplate.opsForValue().set(detailsCacheKey, articleDetailsVO, 10, TimeUnit.MINUTES);
        }

        redisTemplate.opsForZSet().incrementScore("article:hot", id, 1);
        articleMapper.update(null,new UpdateWrapper<Article>()
                .eq("id", id)
                .setSql("view_count = view_count + 1"));

        if (UserContext.getUserId() == null) {
            articleDetailsVO.setLiked(false);
        }else {
            articleDetailsVO.setLiked(likeMapper.selectCount(new QueryWrapper<Like>()
                    .eq("article_id", id).eq("user_id", UserContext.getUserId()))
                    > 0);
        }
        log.info("文章详情查询成功");

        return Result.success(articleDetailsVO);
    }


    public Result updateArticle(Long id, PublishArticleDTO updateArticleDTO) {
        if (id == null || updateArticleDTO == null ) {
            return Result.fail(Result.PARAMETER_ERROR,"没有该文章");
        }

        Article article = articleMapper.selectById(id);
        if (!UserContext.getUserId().equals(article.getAuthorId())) {
            return Result.fail(Result.NO_PERMISSION, "无修改权限");
        }
        if (article == null) {
            return Result.fail(Result.PARAMETER_ERROR,"没有该文章");
        }
        BeanUtils.copyProperties(updateArticleDTO, article);
        articleMapper.updateById(article);
        redisTemplate.delete("article:detail:" + id);
        return Result.success(Map.of("id", id));
    }

    @Transactional(rollbackFor = Exception.class)
    public Result deleteArticle(Long id) {
        if (id == null) {
            return Result.fail(Result.PARAMETER_ERROR,"没有该文章");
        }
        Article article = articleMapper.selectById(id);
        if (article == null) {
            return Result.fail(Result.PARAMETER_ERROR,"没有该文章");
        }
        User currentUser = userMapper.selectById(UserContext.getUserId());
        if (!UserContext.getUserId().equals(article.getAuthorId()) && currentUser.getRole() != 1) {
            return Result.fail(Result.NO_PERMISSION,"无权限");
        }
        articleMapper.deleteById(id);
        likeMapper.delete(new QueryWrapper<Like>().eq("article_id", id));
        commentMapper.delete(new QueryWrapper<Comment>().eq("article_id", id));
        redisTemplate.delete("article:detail:" + id);
        redisTemplate.opsForZSet().remove("article:hot", id);
        return Result.success();
    }

    public Result hotArticles() {
        Set<Object> hotList = redisTemplate.opsForZSet().reverseRange("article:hot", 0, 9);
        if (hotList == null || hotList.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        List<HotArticlesVO> hotArticlesVOList = new ArrayList<>();
        int i = 0;
        for (Object id: hotList) {
            HotArticlesVO hotArticlesVO = new HotArticlesVO();
            Article article = articleMapper.selectById(Long.valueOf(id.toString()));
            BeanUtils.copyProperties(article, hotArticlesVO);
            hotArticlesVO.setRank(++i);
            hotArticlesVO.setAuthorName(userMapper.selectById(article.getAuthorId()).getUsername());
            hotArticlesVOList.add(hotArticlesVO);
        }

        log.info("热门榜查询成功");
        return Result.success(hotArticlesVOList);
    }
}
