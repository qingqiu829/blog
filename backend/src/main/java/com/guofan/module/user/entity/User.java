package com.guofan.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("`user`")
public class User {
    private Long id;
    private String username;
    private String password;
    private String email;
    private Integer role;
    private Date createdTime;
}
