package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Comment;
import com.ecommerce.onlineshopping.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping("/product/{productId}")
    public Result<Map<String, Object>> getProductComments(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return commentService.getProductComments(productId, page, size);
    }

    @PostMapping
    public Result<String> addComment(HttpServletRequest request, @RequestBody Comment comment) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return commentService.addComment(userId, comment);
    }
}
