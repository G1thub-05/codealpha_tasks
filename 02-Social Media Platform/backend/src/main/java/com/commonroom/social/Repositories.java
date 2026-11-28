package com.commonroom.social;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

interface UserRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsername(String username);
    Optional<UserAccount> findByEmail(String email);
}
interface PostRepository extends JpaRepository<Post, Long> { List<Post> findAllByOrderByCreatedAtDesc(); long countByAuthorId(Long authorId); }
interface CommentRepository extends JpaRepository<PostComment, Long> { List<PostComment> findByPostIdOrderByCreatedAtAsc(Long postId); long countByPostId(Long postId); }
interface FollowRepository extends JpaRepository<Follow, Long> {
    Optional<Follow> findByFollowerIdAndFollowedId(Long followerId, Long followedId);
    long countByFollowedId(Long userId); long countByFollowerId(Long userId);
    List<Follow> findByFollowerId(Long userId);
}
interface LikeRepository extends JpaRepository<PostLike, Long> {
    Optional<PostLike> findByUserIdAndPostId(Long userId, Long postId);
    long countByPostId(Long postId);
}
