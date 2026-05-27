package com.example.linkedinProject.notificatonService.service;

import com.example.linkedinProject.notificatonService.entity.Notification;
import com.example.linkedinProject.notificatonService.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository notificationRepository;
    public void addNotification(Notification notification) {
        log.info("Adding notification to db, content: {}", notification.getMessage());
        notification = notificationRepository.save(notification);

    }
}
