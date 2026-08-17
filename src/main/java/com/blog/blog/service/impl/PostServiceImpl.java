package com.blog.blog.service.impl;

import com.blog.blog.dto.PostDto;
import com.blog.blog.entity.Post;
import com.blog.blog.entity.User;
import com.blog.blog.mapper.PostMapper;
import com.blog.blog.repository.PostRepository;
import com.blog.blog.repository.UserRepository;
import com.blog.blog.service.PostService;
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
public class PostServiceImpl implements PostService {
    private PostRepository postRepository;
    private UserRepository userRepository;

    public PostServiceImpl(PostRepository postRepository,UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> findAllPosts() {

        List<Post> posts = postRepository.findAll();
        return posts.stream().
                map((post)-> PostMapper.mapToPostDto(post)).
                collect(Collectors.toList());
    }

    @Override
    public void createPost(PostDto postDto) {
        String email = SecurityUtils.getCurrentUser().getUsername();
        User user = userRepository.findByEmail(email);
        Post post = PostMapper.mapToPost(postDto);
        post.setId(null);
        post.setUrl(generateUniqueUrl(postDto.getUrl(), null));
        post.setCreatedBy(user);
        postRepository.save(post);
    }

    @Override
    @Transactional(readOnly = true)
    public PostDto findPostById(Long postId) {
        Post post = getPostOrThrow(postId);
        assertOwnerOrAdmin(post.getCreatedBy());
        return PostMapper.mapToPostDto(post);
    }

    @Override
    public void updatePost(PostDto postDto) {
        Post existing = getPostOrThrow(postDto.getId());
        assertOwnerOrAdmin(existing.getCreatedBy());

        existing.setTitle(postDto.getTitle());
        existing.setShortDescription(postDto.getShortDescription());
        existing.setContent(postDto.getContent());
        // url and createdBy are intentionally left untouched so permalinks
        // and original authorship survive an edit, even when an admin edits
        // someone else's post.
        postRepository.save(existing);
    }

    @Override
    public void deletePost(Long postId) {
        Post existing = getPostOrThrow(postId);
        assertOwnerOrAdmin(existing.getCreatedBy());
        postRepository.deleteById(postId);
    }

    @Override
    @Transactional(readOnly = true)
    public PostDto findPostByUrl(String postUrl) {
        Post post = postRepository.findByUrl(postUrl)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        return PostMapper.mapToPostDto(post);
    }

    @Override
    @Transactional(readOnly = true)
    public PostDto findPostByUrlForAdmin(String postUrl) {
        Post post = postRepository.findByUrl(postUrl)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        assertOwnerOrAdmin(post.getCreatedBy());
        return PostMapper.mapToPostDto(post);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> searchPost(String query) {
        List<Post> posts = postRepository.searchPosts(query);
        return posts.stream().
                map((post)->PostMapper.mapToPostDto(post)).
                collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> findPostByUser() {
        String email = SecurityUtils.getCurrentUser().getUsername();
        User user = userRepository.findByEmail(email);
        Long userId = user.getId();
        List<Post> posts = postRepository.findPostsByUser(userId);
        return posts.stream().map((post)->PostMapper.mapToPostDto(post)).collect(Collectors.toList());
    }

    private Post getPostOrThrow(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    // Appends -2, -3, ... to the slug until it no longer collides with another
    // post, since findByUrl assumes uniqueness but nothing enforced it before.
    private String generateUniqueUrl(String baseUrl, Long excludePostId) {
        String candidate = baseUrl;
        int suffix = 2;
        while (true) {
            Post match = postRepository.findByUrl(candidate).orElse(null);
            if (match == null || match.getId().equals(excludePostId)) {
                return candidate;
            }
            candidate = baseUrl + "-" + suffix;
            suffix++;
        }
    }

    private void assertOwnerOrAdmin(User owner) {
        String role = SecurityUtils.getRole();
        if (ROLE.ROLE_ADMIN.name().equals(role)) {
            return;
        }
        String currentEmail = SecurityUtils.getCurrentUser().getUsername();
        if (owner == null || !owner.getEmail().equals(currentEmail)) {
            throw new AccessDeniedException("You do not have permission to access this post");
        }
    }

}
