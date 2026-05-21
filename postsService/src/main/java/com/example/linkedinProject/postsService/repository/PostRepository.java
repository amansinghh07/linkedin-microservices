package com.example.linkedinProject.postsService.repository;

import com.example.linkedinProject.postsService.dto.PostDto;
import com.example.linkedinProject.postsService.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByUserId(Long userId);
}
