package com.example.linkedinProject.connectionService.service;

import com.example.linkedinProject.connectionService.entity.Person;
import com.example.linkedinProject.connectionService.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonService {
    private final PersonRepository personRepository;
     public void createPerson(Long userId,String name){
         Person person = Person.builder()
                 .userId(userId)
                 .name(name)
                 .build();
         log.info("Creating person with userId: {}, name: {}", userId, name);
         // Save the person to the database (you can use a repository here)
         // For example: personRepository.save(person);
         personRepository.save(person);
     }

}
