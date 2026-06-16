package com.guofan.module.article.controller;

import com.guofan.common.Result;
import com.guofan.module.article.dto.PublishArticleDTO;
import com.guofan.module.article.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;


    @PostMapping("/publish")
    public Result publishArticle(@RequestBody PublishArticleDTO publishArticleDTO) {

        return articleService.publishArticle(publishArticleDTO);
    }
    @GetMapping
    public Result articleList(@RequestParam(required = false) String category) {
        return articleService.articleList(category);
    }

    @GetMapping("/{id}")
    public Result articleDetails(@PathVariable Long id) {
        return articleService.articleDetails(id);
    }

    @PutMapping("/{id}/update")
    public Result updateArticle(@PathVariable Long id, @RequestBody PublishArticleDTO updateArticleDTO) {
        return articleService.updateArticle(id, updateArticleDTO);

    }

    @DeleteMapping("/{id}/delete")
    public Result deleteArticle(@PathVariable Long id) {
        return articleService.deleteArticle(id);

    }
    @GetMapping("/hot")
    public Result hotArticles() {
        return articleService.hotArticles();
    }



}
