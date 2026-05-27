package com.example.linkedinProject.connectionService.repository;

import com.example.linkedinProject.connectionService.entity.Person;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface PersonRepository extends Neo4jRepository<Person,Long> {
    Optional<Person>findByUserId(Long userId);
    @Query("""
    MATCH (u:Person {userId: $userId})-[:CONNECTED_TO]-(connection:Person)
    RETURN connection
    """)
    List<Person> getFirstDegreeConnections(
            @Param("userId") Long userId
    );
    @Query("MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person) "+
            "WHERE p1.userId = $senderId AND p2.userId = $recieverId "+
            "RETURN count(r) > 0")
    boolean connectionRequestExists(Long senderId, Long recieverId);
    @Query("MATCH (p1:Person)-[r:REQUESTED_TO]-(p2:Person) "+
            "WHERE p1.userId = $senderId AND p2.userId = $recieverId "+
            "RETURN count(r) > 0")
    boolean alreadyConnected(Long senderId, Long recieverId);
    @Query("MATCH (p1:Person),(p2:Person) "+
            "WHERE p1.userId = $senderId AND p2.userId = $recieverId "+
            "CREATE (p1)-[:REQUESTED_TO]->(p2)")
    void addConnectionRequest(Long senderId, Long recieverId);
    @Query("MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person) "+
            "WHERE p1.userId = $senderId AND p2.userId = $recieverId "+
            "DELETE r "+
            "CREATE (p1)-[:CONNECTED_TO]->(p2)")
    void acceptConnectionRequest(Long senderId, Long recieverId);
    @Query("MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person) "+
            "WHERE p1.userId = $senderId AND p2.userId = $recieverId "+
            "DELETE r ")
    void rejectConnectionRequest(Long senderId, Long recieverId);


}
