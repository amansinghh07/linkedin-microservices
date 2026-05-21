package com.example.linkedinProject.usersService.controller;

import com.example.linkedinProject.usersService.dto.LoginRequestDto;
import com.example.linkedinProject.usersService.dto.SignupRequestDto;
import com.example.linkedinProject.usersService.dto.UserDto;
import com.example.linkedinProject.usersService.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {
   private final AuthService authService;
   @PostMapping("/signup")
    public ResponseEntity<UserDto> signup(@RequestBody SignupRequestDto signupRequestDto) {
       UserDto userDto = authService.signup(signupRequestDto);
       return new ResponseEntity<>(userDto,HttpStatus.CREATED);
   }
   @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequestDto loginRequestDto) {
       String token=authService.login(loginRequestDto);
       return new ResponseEntity<>(token,HttpStatus.OK);
   }
}
