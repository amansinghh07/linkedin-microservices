package com.example.linkedinProject.usersService.service;

import com.example.linkedinProject.usersService.dto.LoginRequestDto;
import com.example.linkedinProject.usersService.dto.SignupRequestDto;
import com.example.linkedinProject.usersService.dto.UserDto;
import com.example.linkedinProject.usersService.entity.User;
import com.example.linkedinProject.usersService.event.UserCreatedEvent;
import com.example.linkedinProject.usersService.exception.BadRequestException;
import com.example.linkedinProject.usersService.repository.UserRepository;
import com.example.linkedinProject.usersService.utils.Bcrypt;
import io.jsonwebtoken.Jwt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final JwtService jwtService;
    private final KafkaTemplate<Long,UserCreatedEvent> userCreatedEventKafkaTemplate;
    public UserDto signup(SignupRequestDto signupRequestDto) {
        log.info("Signup a user wwith email: " + signupRequestDto.getEmail());
        boolean exists=userRepository.existsByEmail(signupRequestDto.getEmail());
        if (exists) {
            throw new BadRequestException("User already exists");
        }
        User user = modelMapper.map(signupRequestDto, User.class);
        user.setPassword(Bcrypt.hash(signupRequestDto.getPassword()));
        user=userRepository.save(user);
        UserCreatedEvent userCreatedEvent=UserCreatedEvent.builder()
                .userId(user.getId())
                .name(user.getName())
                .build();
        userCreatedEventKafkaTemplate.send("user_created_topic",userCreatedEvent);
        return modelMapper.map(user, UserDto.class);
    }

    public String login(LoginRequestDto loginRequestDto) {
        log.info("Login request for user with email: {}",loginRequestDto.getEmail());
        User user=userRepository.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(()-> new BadRequestException("Invalid email or password"));
        boolean passwordMatch=Bcrypt.match(loginRequestDto.getPassword(),user.getPassword());
        if (!passwordMatch) {
            throw new BadRequestException("Invalid email or password");
        }
        return jwtService.generateAccessToken(user);
    }
}
