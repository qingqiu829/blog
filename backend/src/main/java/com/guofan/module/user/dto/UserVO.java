package com.guofan.module.user.dto;

import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String email;
    private Integer role;
}
