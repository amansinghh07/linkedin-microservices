package com.example.linkedinProject.usersService.event;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Data
public class UserCreatedEvent {
   private Long userId;
   private String name;

}
