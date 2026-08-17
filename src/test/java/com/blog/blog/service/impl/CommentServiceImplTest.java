package com.blog.blog.service.impl;

import com.blog.blog.dto.CommentDto;
import com.blog.blog.entity.Comment;
import com.blog.blog.entity.Post;
import com.blog.blog.entity.User;
import com.blog.blog.repository.CommentRepository;
import com.blog.blog.repository.PostRepository;
import com.blog.blog.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private PostRepository postRepository;
    @Mock
    private UserRepository userRepository;

    private CommentServiceImpl commentService;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(String email, String role) {
        UserDetails principal = new org.springframework.security.core.userdetails.User(
                email, "n/a", List.of(new SimpleGrantedAuthority(role)));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void createComment_attachesToPostByUrl() {
        commentService = new CommentServiceImpl(commentRepository, postRepository, userRepository);
        Post post = Post.builder().id(1L).url("hello-world").build();
        when(postRepository.findByUrl("hello-world")).thenReturn(Optional.of(post));

        CommentDto dto = CommentDto.builder().name("Jane").email("jane@x.com").content("nice post").build();
        commentService.createComment("hello-world", dto);

        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(captor.capture());
        assertThat(captor.getValue().getPost()).isSameAs(post);
        assertThat(captor.getValue().getName()).isEqualTo("Jane");
    }

    @Test
    void createComment_missingPost_throws404() {
        commentService = new CommentServiceImpl(commentRepository, postRepository, userRepository);
        when(postRepository.findByUrl("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.createComment("missing", new CommentDto()))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void deleteComment_strangerCannotDeleteCommentOnSomeoneElsesPost() {
        commentService = new CommentServiceImpl(commentRepository, postRepository, userRepository);
        User owner = new User();
        owner.setEmail("owner@x.com");
        Post post = Post.builder().id(1L).createdBy(owner).build();
        Comment comment = Comment.builder().id(10L).post(post).build();
        when(commentRepository.findById(10L)).thenReturn(Optional.of(comment));

        loginAs("intruder@x.com", "ROLE_GUEST");
        assertThatThrownBy(() -> commentService.deleteComment(10L))
                .isInstanceOf(AccessDeniedException.class);
        verify(commentRepository, never()).deleteById(any());
    }

    @Test
    void deleteComment_postOwnerCanDelete() {
        commentService = new CommentServiceImpl(commentRepository, postRepository, userRepository);
        User owner = new User();
        owner.setEmail("owner@x.com");
        Post post = Post.builder().id(1L).createdBy(owner).build();
        Comment comment = Comment.builder().id(10L).post(post).build();
        when(commentRepository.findById(10L)).thenReturn(Optional.of(comment));

        loginAs("owner@x.com", "ROLE_GUEST");
        commentService.deleteComment(10L);
        verify(commentRepository).deleteById(10L);
    }

    @Test
    void deleteComment_adminCanDeleteAnyComment() {
        commentService = new CommentServiceImpl(commentRepository, postRepository, userRepository);
        User owner = new User();
        owner.setEmail("owner@x.com");
        Post post = Post.builder().id(1L).createdBy(owner).build();
        Comment comment = Comment.builder().id(10L).post(post).build();
        when(commentRepository.findById(10L)).thenReturn(Optional.of(comment));

        loginAs("admin@x.com", "ROLE_ADMIN");
        commentService.deleteComment(10L);
        verify(commentRepository).deleteById(10L);
    }
}
