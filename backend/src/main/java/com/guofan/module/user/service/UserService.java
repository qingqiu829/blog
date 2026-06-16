package com.guofan.module.user.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.guofan.common.Result;
import com.guofan.module.user.dto.LoginVO;
import com.guofan.module.user.dto.UserDTO;
import com.guofan.module.user.dto.UserVO;
import com.guofan.module.user.entity.User;
import com.guofan.module.user.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public Result register(UserDTO userDTO) {

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", userDTO.getUsername());
        Long count = userMapper.selectCount(queryWrapper);

        if (count > 0) {
            log.info("用户‘{}’注册失败", userDTO.getUsername());
            return Result.fail(Result.PARAMETER_ERROR, "用户名已经存在");
        }
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        user.setRole(0);
        user.setCreatedTime(new Date());
        user.setPassword(bCryptPasswordEncoder.encode(userDTO.getPassword()));
        userMapper.insert(user);
        log.info("用户‘{}’注册成功", user.getUsername());
        return Result.success();
    }

    public Result login(UserDTO userDTO) {

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", userDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            log.info("用户‘{}’登录失败", userDTO.getUsername());
            return Result.fail(400, "用户名或密码错误");
        }
        boolean match = bCryptPasswordEncoder.matches(userDTO.getPassword(), user.getPassword());
        if (!match) {
            log.info("用户‘{}’登录失败", userDTO.getUsername());
            return Result.fail(400, "用户名或密码错误");
        }
        String token = UUID.randomUUID().toString();

        UserVO userVO = new UserVO();
        LoginVO loginVO = new LoginVO();
        userVO.setId(user.getId());
        userVO.setEmail(user.getEmail());
        userVO.setUsername(user.getUsername());
        userVO.setRole(user.getRole());
        loginVO.setToken(token);
        loginVO.setUser(userVO);
        redisTemplate.opsForValue().set("login:token:" + token, user.getId(), 7, TimeUnit.DAYS);
        log.info("用户‘{}’登录成功", userDTO.getUsername());
        return Result.success(loginVO);
    }

    public Result logout(String token) {
        if (token == null) {
            log.info("用户登出成功");
            return Result.success();
        }
        redisTemplate.delete("login:token:" + token);
        log.info("用户登出成功");
        return Result.success();
    }
}
