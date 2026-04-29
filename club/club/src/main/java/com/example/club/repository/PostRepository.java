package com.example.club.repository;

import com.example.club.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    // This will fetch posts starting from the newest ones
    List<Post> findAllByOrderByCreatedAtDesc();
}