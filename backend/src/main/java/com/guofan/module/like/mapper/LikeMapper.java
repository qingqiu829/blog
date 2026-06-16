package com.guofan.module.like.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guofan.module.like.entity.Like;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

@Mapper
public interface LikeMapper extends BaseMapper<Like> {
}
