package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Comment;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.repository.CommentRepository;
import com.ecommerce.onlineshopping.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    public Result<Map<String, Object>> getProductComments(Long productId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Comment> commentPage = commentRepository.findByProductId(productId, pageable);

        // Populate usernames
        List<Comment> comments = commentPage.getContent();
        if (!comments.isEmpty()) {
            List<Long> userIds = comments.stream().map(Comment::getUserId).collect(Collectors.toList());
            List<User> users = userRepository.findAllById(userIds);
            Map<Long, String> userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));
            
            for (Comment c : comments) {
                c.setUsername(userMap.get(c.getUserId()));
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", comments);
        data.put("total", commentPage.getTotalElements());
        data.put("pages", commentPage.getTotalPages());
        data.put("current", commentPage.getNumber() + 1);

        return Result.success(data);
    }

    public Result<String> addComment(Long userId, Comment comment) {
        if (userId == null || comment == null) {
            return Result.error("参数不完整");
        }
        if (commentRepository.existsByOrderItemId(comment.getOrderItemId())) {
            return Result.error("该商品已评价");
        }

        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            comment.setUserId(userId);
            // comment.setUsername(userOpt.get().getUsername()); // Removed redundant field
            commentRepository.save(comment);
            return Result.success("评价成功", null);
        }
        return Result.error("用户不存在");
    }
}
