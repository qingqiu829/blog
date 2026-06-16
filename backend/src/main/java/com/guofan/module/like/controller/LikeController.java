package com.guofan.module.like.controller;

import com.guofan.common.Result;
import com.guofan.module.like.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/articles/{id}/like")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @PostMapping
    public Result like(@PathVariable Long id) {
        return likeService.like(id);
    }

    @DeleteMapping
    public Result unlike(@PathVariable Long id) {
        return likeService.unlike(id);
    }

}
