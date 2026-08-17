package com.blog.blog.service.impl;

import com.blog.blog.dto.PostDto;
import com.blog.blog.entity.Post;
import com.blog.blog.entity.User;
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
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;
    @Mock
    private UserRepository userRepository;

    private PostServiceImpl postService;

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

    private User user(Long id, String email) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        return u;
    }

    @Test
    void createPost_setsCreatedByCurrentUser_andDedupesUrl() {
        postService = new PostServiceImpl(postRepository, userRepository);
        loginAs("author@x.com", "ROLE_GUEST");
        User author = user(1L, "author@x.com");
        when(userRepository.findByEmail("author@x.com")).thenReturn(author);

        // first candidate slug already taken by someone else -> service should suffix it
        Post collision = Post.builder().id(99L).url("my-post").build();
        when(postRepository.findByUrl("my-post")).thenReturn(Optional.of(collision));
        when(postRepository.findByUrl("my-post-2")).thenReturn(Optional.empty());

        PostDto dto = PostDto.builder().title("My Post").url("my-post")
                .content("content").shortDescription("desc").build();

        postService.createPost(dto);

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        Post saved = captor.getValue();
        assertThat(saved.getCreatedBy()).isSameAs(author);
        assertThat(saved.getUrl()).isEqualTo("my-post-2");
    }

    @Test
    void findPostById_ownerCanAccess_strangerCannot() {
        postService = new PostServiceImpl(postRepository, userRepository);
        User owner = user(1L, "owner@x.com");
        Post post = Post.builder().id(5L).title("t").content("c").shortDescription("d")
                .url("u").createdBy(owner).build();
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        loginAs("owner@x.com", "ROLE_GUEST");
        PostDto dto = postService.findPostById(5L);
        assertThat(dto.getId()).isEqualTo(5L);

        loginAs("stranger@x.com", "ROLE_GUEST");
        assertThatThrownBy(() -> postService.findPostById(5L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void findPostById_adminCanAccessAnyPost() {
        postService = new PostServiceImpl(postRepository, userRepository);
        User owner = user(1L, "owner@x.com");
        Post post = Post.builder().id(5L).title("t").content("c").shortDescription("d")
                .url("u").createdBy(owner).build();
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        loginAs("admin@x.com", "ROLE_ADMIN");
        PostDto dto = postService.findPostById(5L);
        assertThat(dto.getId()).isEqualTo(5L);
    }

    @Test
    void findPostById_missingPost_throws404() {
        postService = new PostServiceImpl(postRepository, userRepository);
        when(postRepository.findById(404L)).thenReturn(Optional.empty());
        loginAs("owner@x.com", "ROLE_GUEST");

        assertThatThrownBy(() -> postService.findPostById(404L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void updatePost_preservesOriginalAuthorAndUrl_whenAdminEditsGuestPost() {
        postService = new PostServiceImpl(postRepository, userRepository);
        User guestAuthor = user(2L, "guest@x.com");
        Post existing = Post.builder().id(7L).title("old").content("old-c")
                .shortDescription("old-d").url("old-url").createdBy(guestAuthor).build();
        when(postRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        loginAs("admin@x.com", "ROLE_ADMIN");
        PostDto update = PostDto.builder().id(7L).title("new title")
                .content("new content").shortDescription("new desc").build();

        postService.updatePost(update);

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        Post saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("new title");
        assertThat(saved.getUrl()).isEqualTo("old-url");
        assertThat(saved.getCreatedBy()).isSameAs(guestAuthor);
    }

    @Test
    void updatePost_guestCannotEditAnothersPost() {
        postService = new PostServiceImpl(postRepository, userRepository);
        User owner = user(1L, "owner@x.com");
        Post existing = Post.builder().id(7L).title("old").content("c").shortDescription("d")
                .url("url").createdBy(owner).build();
        when(postRepository.findById(7L)).thenReturn(Optional.of(existing));

        loginAs("intruder@x.com", "ROLE_GUEST");
        PostDto update = PostDto.builder().id(7L).title("hacked").content("c").shortDescription("d").build();

        assertThatThrownBy(() -> postService.updatePost(update))
                .isInstanceOf(AccessDeniedException.class);
        verify(postRepository, never()).save(any());
    }

    @Test
    void deletePost_guestCannotDeleteAnothersPost() {
        postService = new PostServiceImpl(postRepository, userRepository);
        User owner = user(1L, "owner@x.com");
        Post existing = Post.builder().id(9L).title("t").content("c").shortDescription("d")
                .url("url").createdBy(owner).build();
        when(postRepository.findById(9L)).thenReturn(Optional.of(existing));

        loginAs("intruder@x.com", "ROLE_GUEST");
        assertThatThrownBy(() -> postService.deletePost(9L))
                .isInstanceOf(AccessDeniedException.class);
        verify(postRepository, never()).deleteById(any());
    }

    @Test
    void deletePost_ownerCanDeleteOwnPost() {
        postService = new PostServiceImpl(postRepository, userRepository);
        User owner = user(1L, "owner@x.com");
        Post existing = Post.builder().id(9L).title("t").content("c").shortDescription("d")
                .url("url").createdBy(owner).build();
        when(postRepository.findById(9L)).thenReturn(Optional.of(existing));

        loginAs("owner@x.com", "ROLE_GUEST");
        postService.deletePost(9L);
        verify(postRepository).deleteById(9L);
    }
}
