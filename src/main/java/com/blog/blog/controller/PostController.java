package com.blog.blog.controller;
import com.blog.blog.dto.CommentDto;
import com.blog.blog.dto.PostDto;
import com.blog.blog.service.CommentService;
import com.blog.blog.service.PostService;
import com.blog.blog.util.ROLE;
import com.blog.blog.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@Controller
public class PostController {
    private  PostService postService;
    private CommentService commentService;
    public PostController(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @GetMapping("/admin/posts")
    public String posts(Model model)
    {
        String role = SecurityUtils.getRole();
        List<PostDto> posts = null;
        if (ROLE.ROLE_ADMIN.name().equals(role))
        {
            // display all posts of the ROLE_GUEST AND ROLE_ADMIN
            posts = postService.findAllPosts();
        }
        else{
            posts = postService.findPostByUser();
        }
        model.addAttribute("posts",posts);
        return "admin/posts";
    }
    @GetMapping("admin/posts/newpost")
    public String newPost(Model model)
    {
        PostDto postDto = new PostDto();
        model.addAttribute("post",postDto);
        return "admin/create_post";
    }
    @PostMapping("/admin/posts")
    public String createPost(@Valid @ModelAttribute("post") PostDto postDto,
                             BindingResult result,
                             Model model)
    {
        if(result.hasErrors())
        {
            model.addAttribute("post",postDto);
            return "admin/create_post";
        }
        postDto.setUrl(getUrl(postDto.getTitle()));
        postService.createPost(postDto);
        return "redirect:/admin/posts";
    }

    @GetMapping("admin/posts/{postId}/edit")
    public String editPost(@PathVariable("postId")Long postId,
                           Model model)
    {
        PostDto postDto = postService.findPostById(postId);
        model.addAttribute("post",postDto);
        return "admin/edit_post";
    }
    @PostMapping("admin/posts/{postId}")
    public String updatePost(@PathVariable("postId") Long postId,
                             @Valid @ModelAttribute("post") PostDto post,
                             BindingResult result, Model model) {
        if(result.hasErrors())
        {
            model.addAttribute("post",post);
            return "admin/edit_post";
        }
        post.setId(postId);
        postService.updatePost(post);
        return "redirect:/admin/posts";

    }
    @PostMapping("/admin/posts/{postId}/delete")
    public String deletePost(@PathVariable("postId") Long postId)
    {
        postService.deletePost(Long.valueOf(postId));
        return "redirect:/admin/posts";
    }
    @GetMapping("admin/posts/{postUrl}/view")
    public String viewPost(@PathVariable("postUrl") String postUrl,
                           Model model)
    {
        PostDto postDto = postService.findPostByUrlForAdmin(postUrl);
        model.addAttribute("post",postDto);
        return "admin/view_post";
    }
    @GetMapping("/admin/posts/search")
    public String searchPost(@RequestParam(value="query")String query,
                             Model model)
    {
        List<PostDto> posts = postService.searchPost(query);
        model.addAttribute("posts",posts);
        return "admin/posts";
    }
    @GetMapping("/admin/posts/comments")
    public String postComments(Model model){
        String role = SecurityUtils.getRole();
        List<CommentDto> comments = null;
        if(ROLE.ROLE_ADMIN.name().equals(role))
        {
            comments = commentService.findAllComments();
        }
        else{
            comments = commentService.findCommentsByPost();
        }
        model.addAttribute("comments",comments);
        return "admin/comments";
    }
    @PostMapping("/admin/posts/comments/{commentId}/delete")
    public String deleteComment(@PathVariable("commentId")Long commentId){
        commentService.deleteComment(commentId);
        return "redirect:/admin/posts/comments";
    }
    // Explicit Azerbaijani/Turkish letter -> ASCII mapping, applied before any
    // generic case-folding. Deliberately NOT using String.toLowerCase() (no
    // Locale arg): under a tr/az JVM default locale, "I".toLowerCase() yields
    // dotless "ı", and outside that locale "İ".toLowerCase() yields "i" plus a
    // combining dot mark - both cases then got silently dropped by the
    // non-ASCII cleanup regex, producing gaps like "spring-boot-ile--lk...".
    // Mapping both "I" and "İ" (and their lowercase forms) to plain "i" keeps
    // slug generation deterministic regardless of server locale.
    private static final Map<Character, Character> AZ_SLUG_CHAR_MAP = Map.ofEntries(
            Map.entry('ə', 'e'), Map.entry('Ə', 'e'),
            Map.entry('ı', 'i'), Map.entry('I', 'i'),
            Map.entry('i', 'i'), Map.entry('İ', 'i'),
            Map.entry('ö', 'o'), Map.entry('Ö', 'o'),
            Map.entry('ü', 'u'), Map.entry('Ü', 'u'),
            Map.entry('ç', 'c'), Map.entry('Ç', 'c'),
            Map.entry('ş', 's'), Map.entry('Ş', 's'),
            Map.entry('ğ', 'g'), Map.entry('Ğ', 'g')
    );

    private static String getUrl(String postTitle)
    {
        StringBuilder slug = new StringBuilder();
        for (char c : postTitle.trim().toCharArray())
        {
            Character mapped = AZ_SLUG_CHAR_MAP.get(c);
            if (mapped != null)
            {
                slug.append(mapped.charValue());
            }
            else if (c >= 'a' && c <= 'z')
            {
                slug.append(c);
            }
            else if (c >= 'A' && c <= 'Z')
            {
                slug.append((char) (c + 32));
            }
            else if (c >= '0' && c <= '9')
            {
                slug.append(c);
            }
            else
            {
                // whitespace, punctuation, or any other character becomes a separator
                slug.append('-');
            }
        }
        String url = slug.toString()
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
        return url.isEmpty() ? "post" : url;
    }





}
