package com.example.linkedinProject.postsService.service;

import com.example.linkedinProject.postsService.auth.AuthContextHolder;
import com.example.linkedinProject.postsService.client.ConnectionsServiceClient;
import com.example.linkedinProject.postsService.dto.PersonDto;
import com.example.linkedinProject.postsService.dto.PostCreateRequestDto;
import com.example.linkedinProject.postsService.dto.PostDto;
import com.example.linkedinProject.postsService.entity.Post;
import com.example.linkedinProject.postsService.event.PostCreated;
import com.example.linkedinProject.postsService.exception.ResourceNotFoundException;
import com.example.linkedinProject.postsService.repository.PostRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.file.ReadOnlyFileSystemException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final ConnectionsServiceClient connectionsServiceClient;
    private final KafkaTemplate<Long, PostCreated> postCreatedKafkaTemplate;
    public PostDto createPost(PostCreateRequestDto postCreateRequestDto,Long userId) {
        log.info("Creating post for user with id: {}", userId);
        Post post=modelMapper.map(postCreateRequestDto,Post.class);
        post.setUserId(userId);
        post=postRepository.save(post);
        List<PersonDto> personDtoList=connectionsServiceClient.getFirstDegreeConnectionsOfUser(userId);
        for(PersonDto person:personDtoList){ //send notification to each connection
            PostCreated postCreated=PostCreated.builder().
                    postId(post.getId()).
                    content(post.getContent()).
                    userId(person.getUserId()).
                    ownerUserId(userId).
                    build();
            postCreatedKafkaTemplate.send("post_created_topic", postCreated);
        }
        return modelMapper.map(post,PostDto.class);
    }
    public PostDto getPostById(Long postId) {
        log.info("Getting post with id: {}", postId);
        Long userId = AuthContextHolder.getCurrentUserId();
        //TODO: Remove in future
        //Call the connections service from the posts service and pass the userId inside the headers
        List<PersonDto> personDtoList = connectionsServiceClient.getFirstDegreeConnectionsOfUser(userId);
        Post post=postRepository.findById(postId).orElseThrow(()->new ResourceNotFoundException("Post not found with id: "+postId));
        return modelMapper.map(post,PostDto.class);

    }
    public List<PostDto> getAllPostsOfUser(Long userId) {
        log.info("Getting all posts of user with id: {}", userId);
        return postRepository.findByUserId(userId).stream()
                .map(post -> modelMapper.map(post, PostDto.class))
                .toList();
    }
}
