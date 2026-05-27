package com.example.linkedinProject.connectionService.service;

import com.example.linkedinProject.connectionService.auth.AuthContextHolder;
import com.example.linkedinProject.connectionService.entity.Person;
import com.example.linkedinProject.connectionService.exception.BadRequestException;
import com.example.linkedinProject.connectionService.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConnectionsService {
    private final PersonRepository personRepository;
    public List<Person> getFirstDegreeConnectionsOfUser(Long userId) {
        log.info("Getting first degree connections of user with id: {}", userId);
        return personRepository.getFirstDegreeConnections(userId);
    }
    public void sendConnectionRequest(Long recieverId) {
        Long sendId = AuthContextHolder.getCurrentUserId();
        // Implement the logic to send a connection request here
        if(sendId.equals(recieverId)) {
            throw new BadRequestException( "User cannot send connection request to themselves");
        }
        boolean alreadySentRequest=personRepository.connectionRequestExists(sendId,recieverId);
        if(alreadySentRequest) {
            throw new BadRequestException("Connection request already exists, cannot send again");
        }
        boolean alreadyConnected=personRepository.alreadyConnected(recieverId,sendId);
        if(alreadyConnected) {
            throw new BadRequestException("Already connected users,cannot add connection request");
        }
        personRepository.addConnectionRequest(sendId,recieverId);
        log.info("Successfully sent connection request");
    }
    public void acceptConnectionRequest(Long senderId) {
        Long recieverId = AuthContextHolder.getCurrentUserId();
        log.info("Accepting connection request with senderId: {},recieverId: {}", senderId, recieverId);
        if (senderId.equals(recieverId)) {
            throw new BadRequestException("Both sender and reciever are the same");
        }
        boolean alreadyConnected = personRepository.alreadyConnected(senderId, recieverId);
        if (alreadyConnected) {
            throw new BadRequestException("Already connected users,cannot accept connection request again");
        }
        boolean alreadySentRequest = personRepository.connectionRequestExists(senderId, recieverId);
        if (!alreadySentRequest) {
            throw new BadRequestException("Connection request does not exist, cannot accept without request");
        }
        personRepository.acceptConnectionRequest(senderId, recieverId);
        log.info("Successfully accepted connection request with senderId: {},recieverId: {}", senderId, recieverId);
    }
    public void rejectConnectionRequest(Long senderId) {
        Long recieverId = AuthContextHolder.getCurrentUserId();
        log.info("Rejecting connection request with senderId: {},recieverId: {}", senderId, recieverId);
        if (senderId.equals(recieverId)) {
            throw new BadRequestException("Both sender and reciever are the same");
        }
        boolean alreadySentRequest = personRepository.connectionRequestExists(senderId, recieverId);
        if (!alreadySentRequest) {
            throw new BadRequestException("Connection request does not exist, cannot reject without request");
        }
        personRepository.rejectConnectionRequest(senderId, recieverId);
        log.info("Successfully rejected connection request with senderId: {},recieverId: {}", senderId, recieverId);
    }

}
