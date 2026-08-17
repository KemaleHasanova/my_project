package com.blog.blog;

import com.blog.blog.entity.Post;
import com.blog.blog.entity.Role;
import com.blog.blog.entity.User;
import com.blog.blog.repository.CommentRepository;
import com.blog.blog.repository.PostRepository;
import com.blog.blog.repository.RoleRepository;
import com.blog.blog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end verification of the real HTTP flows: registration, login gating,
 * CSRF enforcement, role-based authorization, post/comment CRUD and search.
 * Runs against an in-memory H2 database (see src/test/resources/application.properties).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BlogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private User adminUser;
    private User guestUser;
    private User otherGuestUser;

    @BeforeEach
    void setUp() {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN");
        Role guestRole = roleRepository.findByName("ROLE_GUEST");

        adminUser = createUser("admin-test@blog.com", adminRole);
        guestUser = createUser("guest1@blog.com", guestRole);
        otherGuestUser = createUser("guest2@blog.com", guestRole);
    }

    private User createUser(String email, Role role) {
        User existing = userRepository.findByEmail(email);
        if (existing != null) {
            return existing;
        }
        User user = new User();
        user.setName("Test " + email);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("Password1"));
        user.setRoles(new ArrayList<>(Arrays.asList(role)));
        return userRepository.save(user);
    }

    private Post createPost(String title, User author) {
        Post post = Post.builder()
                .title(title)
                .url(title.toLowerCase().replaceAll("\\s+", "-"))
                .content("content of " + title)
                .shortDescription("desc")
                .createdBy(author)
                .build();
        return postRepository.save(post);
    }

    // ---- Data seeding (DataInitializer) ----

    @Test
    void rolesAndDefaultAdminAreSeededOnStartup() {
        assertThat(roleRepository.findByName("ROLE_ADMIN")).isNotNull();
        assertThat(roleRepository.findByName("ROLE_GUEST")).isNotNull();
        assertThat(userRepository.findByEmail("admin@blog.com")).isNotNull();
    }

    // ---- Public access ----

    @Test
    void homePageIsPubliclyAccessible() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("blog/view_posts"));
    }

    @Test
    void loginPageIsPubliclyAccessible() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void adminAreaRedirectsAnonymousUserToLogin() throws Exception {
        mockMvc.perform(get("/admin/posts"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // ---- Registration ----

    @Test
    void registrationSucceeds_andDefaultsToGuestRole() throws Exception {
        mockMvc.perform(post("/register/save").with(csrf())
                        .param("firstName", "New")
                        .param("lastName", "User")
                        .param("email", "newuser@blog.com")
                        .param("password", "SecurePass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register?success"));

        User saved = userRepository.findByEmail("newuser@blog.com");
        assertThat(saved).isNotNull();
        assertThat(saved.getRoles()).extracting(Role::getName).containsExactly("ROLE_GUEST");
        assertThat(saved.getPassword()).isNotEqualTo("SecurePass1");
    }

    @Test
    void registrationWithoutCsrfIsRejected() throws Exception {
        mockMvc.perform(post("/register/save")
                        .param("firstName", "New")
                        .param("lastName", "User")
                        .param("email", "nocsrf@blog.com")
                        .param("password", "SecurePass1"))
                .andExpect(status().isForbidden());

        assertThat(userRepository.findByEmail("nocsrf@blog.com")).isNull();
    }

    @Test
    void registrationRejectsDuplicateEmail() throws Exception {
        mockMvc.perform(post("/register/save").with(csrf())
                        .param("firstName", "Dup")
                        .param("lastName", "User")
                        .param("email", "guest1@blog.com")
                        .param("password", "SecurePass1"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("user", "email"));
    }

    @Test
    void registrationRejectsShortPassword() throws Exception {
        mockMvc.perform(post("/register/save").with(csrf())
                        .param("firstName", "New")
                        .param("lastName", "User")
                        .param("email", "shortpw@blog.com")
                        .param("password", "123"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("user", "password"));
    }

    // ---- Post CRUD & authorization ----

    @Test
    @WithMockUser(username = "admin-test@blog.com", roles = "ADMIN")
    void adminCanCreateAndViewPost() throws Exception {
        mockMvc.perform(post("/admin/posts").with(csrf())
                        .param("title", "Hello World")
                        .param("content", "Some content")
                        .param("shortDescription", "short"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/posts"));

        Post saved = postRepository.findByUrl("hello-world").orElseThrow();
        assertThat(saved.getCreatedBy().getEmail()).isEqualTo("admin-test@blog.com");
    }

    @Test
    @WithMockUser(username = "guest1@blog.com", roles = "GUEST")
    void guestCannotEditAnotherUsersPost() throws Exception {
        Post adminPost = createPost("Admin Only Post", adminUser);

        mockMvc.perform(get("/admin/posts/{postId}/edit", adminPost.getId()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/posts/{postId}", adminPost.getId()).with(csrf())
                        .param("title", "hacked")
                        .param("content", "hacked")
                        .param("shortDescription", "hacked"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "guest1@blog.com", roles = "GUEST")
    void guestCannotDeleteAnotherUsersPost() throws Exception {
        Post adminPost = createPost("Do Not Delete", adminUser);

        mockMvc.perform(post("/admin/posts/{postId}/delete", adminPost.getId()).with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(postRepository.findById(adminPost.getId())).isPresent();
    }

    @Test
    @WithMockUser(username = "guest1@blog.com", roles = "GUEST")
    void guestCanEditAndDeleteOwnPost() throws Exception {
        Post ownPost = createPost("My Own Post", guestUser);

        mockMvc.perform(post("/admin/posts/{postId}", ownPost.getId()).with(csrf())
                        .param("title", "Updated Title")
                        .param("content", "updated content")
                        .param("shortDescription", "updated desc"))
                .andExpect(status().is3xxRedirection());

        Post updated = postRepository.findById(ownPost.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("Updated Title");
        assertThat(updated.getUrl()).isEqualTo(ownPost.getUrl());

        mockMvc.perform(post("/admin/posts/{postId}/delete", ownPost.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(postRepository.findById(ownPost.getId())).isEmpty();
    }

    @Test
    @WithMockUser(username = "guest1@blog.com", roles = "GUEST")
    void guestSeesOnlyOwnPostsInAdminList() throws Exception {
        createPost("Guest Own Post", guestUser);
        createPost("Another Users Post", otherGuestUser);

        mockMvc.perform(get("/admin/posts"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("posts", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    @WithMockUser(username = "admin-test@blog.com", roles = "ADMIN")
    void adminCommentsListShowsAllComments() throws Exception {
        Post post = createPost("Post With Comments", guestUser);
        commentOn(post, "Commenter One");

        mockMvc.perform(get("/admin/posts/comments"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("comments", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    @WithMockUser(username = "guest1@blog.com", roles = "GUEST")
    void guestCommentsListShowsOnlyCommentsOnOwnPosts() throws Exception {
        Post ownPost = createPost("Guest Post With Comments", guestUser);
        Post othersPost = createPost("Other Post With Comments", otherGuestUser);
        commentOn(ownPost, "On my post");
        commentOn(othersPost, "On someone else's post");

        // This exercises CommentRepository.findCommentByPost's native join query,
        // which previously had a missing ON clause and threw a SQL syntax error.
        mockMvc.perform(get("/admin/posts/comments"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("comments", org.hamcrest.Matchers.hasSize(1)));
    }

    private void commentOn(Post post, String commenterName) {
        com.blog.blog.entity.Comment comment = com.blog.blog.entity.Comment.builder()
                .name(commenterName).email("x@x.com").content("hi").post(post).build();
        commentRepository.save(comment);
    }

    @Test
    @WithMockUser(username = "admin-test@blog.com", roles = "ADMIN")
    void duplicateTitlesGetUniqueSlugs() throws Exception {
        mockMvc.perform(post("/admin/posts").with(csrf())
                        .param("title", "Same Title")
                        .param("content", "content 1")
                        .param("shortDescription", "desc 1"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/admin/posts").with(csrf())
                        .param("title", "Same Title")
                        .param("content", "content 2")
                        .param("shortDescription", "desc 2"))
                .andExpect(status().is3xxRedirection());

        assertThat(postRepository.findByUrl("same-title-2")).isPresent();
    }

    private void createPostViaHttp(String title) throws Exception {
        mockMvc.perform(post("/admin/posts").with(csrf())
                        .param("title", title)
                        .param("content", "content")
                        .param("shortDescription", "desc"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "admin-test@blog.com", roles = "ADMIN")
    void postSlug_normalizesAzerbaijaniLettersAndPunctuation() throws Exception {
        createPostViaHttp("Java və Spring Boot");
        assertThat(postRepository.findByUrl("java-ve-spring-boot")).isPresent();

        createPostViaHttp("Azərbaycan proqramlaşdırması");
        assertThat(postRepository.findByUrl("azerbaycan-proqramlasdirmasi")).isPresent();

        createPostViaHttp("Hello World!");
        assertThat(postRepository.findByUrl("hello-world")).isPresent();

        createPostViaHttp("Getting Started with Spring Boot");
        assertThat(postRepository.findByUrl("getting-started-with-spring-boot")).isPresent();

        createPostViaHttp("Java    Spring");
        assertThat(postRepository.findByUrl("java-spring")).isPresent();

        createPostViaHttp("Hello!!! World???");
        assertThat(postRepository.findByUrl("hello-world-2")).isPresent();

        createPostViaHttp("C++ & Java: A #1 Comparison!");
        assertThat(postRepository.findByUrl("c-java-a-1-comparison")).isPresent();
    }

    @Test
    @WithMockUser(username = "admin-test@blog.com", roles = "ADMIN")
    void postSlug_dottedAndDotlessITreatedTheSame_andStillDeduplicated() throws Exception {
        // "İ" = capital dotted I (İ), "ı" = lowercase dotless i (ı).
        // Both spellings of "I" must normalize to the same plain "i" so the
        // slug is deterministic no matter which server locale is running.
        createPostViaHttp("İlk Addımlar");
        assertThat(postRepository.findByUrl("ilk-addimlar")).isPresent();

        createPostViaHttp("Ilk Addımlar");
        assertThat(postRepository.findByUrl("ilk-addimlar-2")).isPresent();

        createPostViaHttp("İLK ADDIMLAR");
        assertThat(postRepository.findByUrl("ilk-addimlar-3")).isPresent();
    }

    // ---- Public post view & comments ----

    @Test
    void publicUserCanViewPostAndAddComment() throws Exception {
        Post post = createPost("Public Post", adminUser);

        mockMvc.perform(get("/post/{postUrl}", post.getUrl()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Public Post")));

        mockMvc.perform(post("/{postUrl}/comments", post.getUrl()).with(csrf())
                        .param("name", "Visitor")
                        .param("email", "visitor@example.com")
                        .param("content", "Great post!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/post/" + post.getUrl()));

        // The Post entity loaded earlier in this same transaction/session keeps a
        // stale snapshot of its lazy comments collection, so assert via a fresh
        // repository query rather than navigating post.getComments() again.
        assertThat(commentRepository.findAll())
                .anyMatch(c -> c.getPost().getId().equals(post.getId()) && c.getName().equals("Visitor"));
    }

    @Test
    void commentWithInvalidEmailIsRejected() throws Exception {
        Post post = createPost("Comment Validation Post", adminUser);

        mockMvc.perform(post("/{postUrl}/comments", post.getUrl()).with(csrf())
                        .param("name", "Visitor")
                        .param("email", "not-an-email")
                        .param("content", "text"))
                .andExpect(status().isOk())
                .andExpect(view().name("blog/blog_post"))
                .andExpect(model().attributeHasFieldErrors("comment", "email"));
    }

    // ---- Search ----

    @Test
    void searchFindsMatchingPostsByTitle() throws Exception {
        createPost("Spring Boot Tutorial", adminUser);
        createPost("Cooking Recipes", adminUser);

        mockMvc.perform(get("/page/search").param("query", "Spring"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Spring Boot Tutorial")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Cooking Recipes"))));
    }
}
