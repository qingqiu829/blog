package com.guofan.module.like.service;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.guofan.common.Result;
import com.guofan.common.UserContext;
import com.guofan.intercepter.LoginInterceptor;
import com.guofan.module.article.entity.Article;
import com.guofan.module.article.mapper.ArticleMapper;
import com.guofan.module.like.entity.Like;
import com.guofan.module.like.mapper.LikeMapper;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class LikeService {
    @Autowired
    private LikeMapper likeMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private RedisTemplate redisTemplate;

    public Result like(Long id) {
        if (id == null) {
            return Result.fail(Result.PARAMETER_ERROR, "点赞失败");
        }

        String lockKey = "lock:like:" + id + ":" + UserContext.getUserId();
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(1, 5, TimeUnit.SECONDS)) {
                return Result.fail(Result.PARAMETER_ERROR, "操作频繁，稍后再试");
            }
            QueryWrapper<Like> checkWrapper = new QueryWrapper<>();
            checkWrapper.eq("article_id", id).eq("user_id", UserContext.getUserId());

            if (likeMapper.selectCount(checkWrapper) > 0) {
                return Result.fail(Result.PARAMETER_ERROR, "已点赞");
            }
            Like like = new Like();
            like.setArticleId(id);
            like.setUserId(UserContext.getUserId());
            like.setCreatedTime(new Date());
            likeMapper.insert(like);
            Article article = articleMapper.selectById(id);
            article.setLikeCount(article.getLikeCount() + 1);
            articleMapper.updateById(article);
            //清除缓存
            redisTemplate.delete("article:detail:" + article.getId());
            log.info("点赞成功");

            return Result.success(Map.of("likeCount", article.getLikeCount(), "liked", true));

        } catch (InterruptedException e) {
            return Result.fail(Result.SERVER_ERROR, "系统错误");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }

    }

    public Result unlike(Long id) {
        if (id == null) {
            return Result.fail(Result.PARAMETER_ERROR, "取消失败");
        }
        String lockKey = "lock:like:" + id + ":" + UserContext.getUserId();
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(1, 5, TimeUnit.SECONDS)) {
                return Result.fail(Result.PARAMETER_ERROR, "操作频繁，稍后再试");
            }
            QueryWrapper<Like> deleteWrapper = new QueryWrapper<>();
            deleteWrapper.eq("article_id", id).eq("user_id", UserContext.getUserId());
            if (likeMapper.selectCount(deleteWrapper) == 0) {
                return Result.fail(Result.PARAMETER_ERROR, "未点赞");
            }
            likeMapper.delete(deleteWrapper);
            Article article = articleMapper.selectById(id);
            article.setLikeCount(article.getLikeCount() - 1);
            articleMapper.updateById(article);

            redisTemplate.delete("article:detail:" + article.getId());
            log.info("取消点赞成功");
            return Result.success(Map.of("likeCount", article.getLikeCount(), "liked", false));
        } catch (InterruptedException e) {
            return Result.fail(Result.SERVER_ERROR, "系统错误");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
