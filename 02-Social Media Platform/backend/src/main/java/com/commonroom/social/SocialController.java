package com.commonroom.social;

import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController @RequestMapping("/api") @org.springframework.transaction.annotation.Transactional(readOnly = true)
class SocialController {
    private final UserRepository users; private final PostRepository posts; private final CommentRepository comments;
    private final FollowRepository follows; private final LikeRepository likes; private final AuthService auth;
    SocialController(UserRepository users, PostRepository posts, CommentRepository comments, FollowRepository follows, LikeRepository likes, AuthService auth) {
        this.users=users; this.posts=posts; this.comments=comments; this.follows=follows; this.likes=likes; this.auth=auth;
    }
    record Register(@NotBlank @Size(min=3,max=24) @Pattern(regexp="[A-Za-z0-9_]+") String username,
                    @NotBlank @Email String email, @NotBlank @Size(min=8,max=72) String password,
                    @NotBlank @Size(max=60) String displayName) {}
    record Login(@NotBlank String username, @NotBlank String password) {}
    record ProfileUpdate(@NotBlank @Size(max=60) String displayName, @Size(max=280) String bio) {}
    record NewPost(@NotBlank @Size(max=1200) String content) {}
    record NewComment(@NotBlank @Size(max=500) String content) {}

    @PostMapping("/guest") Map<String,Object> guest() {
        String token = auth.createGuestSession();
        return Map.of("token", token, "user", profile(auth.require("Bearer " + token)));
    }
    @PostMapping("/auth/register") Map<String,Object> register(@RequestBody @jakarta.validation.Valid Register body) {
        String token=auth.register(body.username().trim().toLowerCase(), body.email().trim().toLowerCase(), body.password(), body.displayName().trim());
        return Map.of("token",token,"user",profile(auth.require("Bearer "+token)));
    }
    @PostMapping("/auth/login") Map<String,Object> login(@RequestBody @jakarta.validation.Valid Login body) {
        String token=auth.login(body.username().trim().toLowerCase(),body.password());
        return Map.of("token",token,"user",profile(auth.require("Bearer "+token)));
    }
    @GetMapping("/me") Map<String,Object> me(@RequestHeader(value="Authorization",required=false) String header) { return profile(auth.require(header)); }
    @PutMapping("/me") @org.springframework.transaction.annotation.Transactional Map<String,Object> updateMe(@RequestHeader(value="Authorization",required=false) String header,@RequestBody @jakarta.validation.Valid ProfileUpdate body) {
        UserAccount user=auth.require(header); user.displayName=body.displayName().trim(); user.bio=body.bio()==null?"":body.bio().trim(); users.save(user); return profile(user);
    }
    @GetMapping("/users") List<Map<String,Object>> people(@RequestHeader(value="Authorization",required=false) String header) {
        UserAccount viewer=auth.require(header); return users.findAll().stream().filter(u->!u.id.equals(viewer.id)).limit(8).map(u->{Map<String,Object> out=profile(u);out.put("followedByMe",follows.findByFollowerIdAndFollowedId(viewer.id,u.id).isPresent());return out;}).toList();
    }
    @GetMapping("/users/{username}") Map<String,Object> user(@PathVariable String username) {
        UserAccount u=users.findByUsername(username.toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found")); return profile(u);
    }
    @PostMapping("/users/{username}/follow") @Transactional Map<String,Object> follow(@RequestHeader(value="Authorization",required=false) String header,@PathVariable String username) {
        UserAccount viewer=auth.require(header), target=findUser(username); if(viewer.id.equals(target.id)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"You cannot follow yourself");
        if(follows.findByFollowerIdAndFollowedId(viewer.id,target.id).isEmpty()) follows.save(new Follow(viewer,target)); return profile(target);
    }
    @DeleteMapping("/users/{username}/follow") @Transactional Map<String,Object> unfollow(@RequestHeader(value="Authorization",required=false) String header,@PathVariable String username) {
        UserAccount viewer=auth.require(header),target=findUser(username); follows.findByFollowerIdAndFollowedId(viewer.id,target.id).ifPresent(follows::delete); return profile(target);
    }
    @GetMapping("/feed") @Transactional(readOnly=true) List<Map<String,Object>> feed(@RequestHeader(value="Authorization",required=false) String header) {
        UserAccount viewer=auth.require(header); return posts.findAllByOrderByCreatedAtDesc().stream().map(p->postView(p,viewer)).toList();
    }
    @PostMapping("/posts") @org.springframework.transaction.annotation.Transactional Map<String,Object> createPost(@RequestHeader(value="Authorization",required=false) String header,@RequestBody @jakarta.validation.Valid NewPost body) {
        UserAccount viewer=auth.require(header); return postView(posts.save(new Post(viewer,body.content().trim())),viewer);
    }
    @PostMapping("/posts/{id}/comments") @Transactional Map<String,Object> comment(@RequestHeader(value="Authorization",required=false) String header,@PathVariable Long id,@RequestBody @jakarta.validation.Valid NewComment body) {
        UserAccount viewer=auth.require(header); Post post=posts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Post not found"));
        comments.save(new PostComment(post,viewer,body.content().trim())); return postView(post,viewer);
    }
    @PostMapping("/posts/{id}/like") @Transactional Map<String,Object> like(@RequestHeader(value="Authorization",required=false) String header,@PathVariable Long id) {
        UserAccount viewer=auth.require(header); Post post=posts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Post not found"));
        if(likes.findByUserIdAndPostId(viewer.id,id).isEmpty()) likes.save(new PostLike(viewer,post)); return postView(post,viewer);
    }
    @DeleteMapping("/posts/{id}/like") @Transactional Map<String,Object> unlike(@RequestHeader(value="Authorization",required=false) String header,@PathVariable Long id) {
        UserAccount viewer=auth.require(header); Post post=posts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Post not found"));
        likes.findByUserIdAndPostId(viewer.id,id).ifPresent(likes::delete); return postView(post,viewer);
    }
    private UserAccount findUser(String username) { return users.findByUsername(username.toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found")); }
    private Map<String,Object> profile(UserAccount u) {
        long followerCount=follows.countByFollowedId(u.id), followingCount=follows.countByFollowerId(u.id);
        Map<String,Object> out=new LinkedHashMap<>(); out.put("id",u.id); out.put("username",u.username); out.put("displayName",u.displayName); out.put("bio",u.bio==null?"":u.bio); out.put("followerCount",followerCount); out.put("followingCount",followingCount); out.put("postCount",posts.countByAuthorId(u.id)); return out;
    }
    private Map<String,Object> postView(Post p,UserAccount viewer) {
        List<Map<String,Object>> commentViews=comments.findByPostIdOrderByCreatedAtAsc(p.id).stream().map(c->{
            Map<String,Object> author=new LinkedHashMap<>();
            author.put("username",c.author.username);
            author.put("displayName",c.author.displayName);
            Map<String,Object> comment=new LinkedHashMap<>();
            comment.put("id",c.id);
            comment.put("content",c.content);
            comment.put("createdAt",c.createdAt);
            comment.put("author",author);
            return comment;
        }).toList();
        Map<String,Object> out=new LinkedHashMap<>(); out.put("id",p.id); out.put("content",p.content); out.put("createdAt",p.createdAt); out.put("author",profile(p.author)); out.put("likeCount",likes.countByPostId(p.id)); out.put("likedByMe",likes.findByUserIdAndPostId(viewer.id,p.id).isPresent()); out.put("comments",commentViews); return out;
    }
}
