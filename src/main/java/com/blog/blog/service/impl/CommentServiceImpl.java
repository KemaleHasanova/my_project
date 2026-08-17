package com.blog.blog.service.impl;

import com.blog.blog.dto.CommentDto;
import com.blog.blog.entity.Comment;
import com.blog.blog.entity.Post;
import com.blog.blog.entity.User;
import com.blog.blog.mapper.CommentMapper;
import com.blog.blog.repository.CommentRepository;
import com.blog.blog.repository.PostRepository;
import com.blog.blog.repository.UserRepository;
import com.blog.blog.service.CommentService;
import com.blog.blog.util.ROLE;
import com.blog.blog.util.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {
    private CommentRepository commentRepository;
    private PostRepository postRepository;
    private UserRepository userRepository;

    public CommentServiceImpl(CommentRepository commentRepository, PostRepository postRepository,UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void createComment(String postUrl, CommentDto commentDto) {
        Post post = postRepository.findByUrl(postUrl)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        Comment comment = CommentMapper.mapToEntity(commentDto);
        comment.setPost(post);
        commentRepository.save(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentDto> findAllComments() {
        List<Comment> comments = commentRepository.findAll();
        return comments.stream().map(CommentMapper::mapToDto).collect(Collectors.toList());
    }

    @Override
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
        assertOwnerOrAdmin(comment.getPost().getCreatedBy());
        commentRepository.deleteById(commentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentDto> findCommentsByPost() {
        String email = SecurityUtils.getCurrentUser().getUsername();
        User createdBy =userRepository.findByEmail(email);
        Long userId = createdBy.getId();
        List<Comment> comments = commentRepository.findCommentByPost(userId);
        return comments.stream().map((comment)->CommentMapper.mapToDto(comment)).collect(Collectors.toList());
    }

    private void assertOwnerOrAdmin(User postOwner) {
        String role = SecurityUtils.getRole();
        if (ROLE.ROLE_ADMIN.name().equals(role)) {
            return;
        }
        String currentEmail = SecurityUtils.getCurrentUser().getUsername();
        if (postOwner == null || !postOwner.getEmail().equals(currentEmail)) {
            throw new AccessDeniedException("You do not have permission to delete this comment");
        }
    }

}
