package com.example.linkedinProject.notificatonService.consumer;

import com.example.linkedinProject.notificatonService.entity.Notification;
import com.example.linkedinProject.postsService.event.PostCreated;
import com.example.linkedinProject.postsService.event.PostLiked;
import com.example.linkedinProject.notificatonService.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
@Service
public class PostsConsumer {
    private final NotificationService notificationService;

    @KafkaListener(topics = "post_created_topic")
    public void handlePostCreated(PostCreated postCreated) {
        log.info("handlePostCreated: {}",postCreated);
        String message=String.format("Your connection with id: %d has created this post: %s",
                postCreated.getOwnerUserId(),postCreated.getContent());
        Notification notification=Notification.builder()
                .message(message)
                .userId(postCreated.getUserId())
                .build();
        notificationService.addNotification(notification);
    }
    @KafkaListener(topics = "post_liked_topic")
    public void handlePostLiked(PostLiked postLiked) {
        log.info("handlePostLiked: {}",postLiked);
        String message=String.format("Your post with id: %d has been liked by user with id: %d",
                postLiked.getPostId(),postLiked.getLikedByUserId());
        Notification notification=Notification.builder()
                .message(message)
                .userId(postLiked.getOwnerUserId())
                .build();
        notificationService.addNotification(notification);
    }
}
