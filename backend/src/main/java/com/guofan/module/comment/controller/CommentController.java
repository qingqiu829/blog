package com.guofan.module.comment.controller;

import com.guofan.common.Result;
import com.guofan.module.comment.dto.CommentDTO;
import com.guofan.module.comment.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
public class CommentController {

    @Autowired
    public CommentService commentService;

    @GetMapping("/{id}/comments")
    public Result getComments(@PathVariable Long id) {
        return commentService.getComments(id);
    }
    @PostMapping("/{id}/comments/publish")
    public Result publishComment(@PathVariable Long id,@RequestBody CommentDTO commentDTO) {
        return commentService.publishComment(id, commentDTO);
    }
    @DeleteMapping("/comments/{id}")
    public Result deleteComment(@PathVariable Long id) {
        return commentService.deleteComment(id);
    }
}
