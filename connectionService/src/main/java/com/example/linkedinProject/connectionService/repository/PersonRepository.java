package com.example.linkedinProject.connectionService.repository;

import com.example.linkedinProject.connectionService.entity.Person;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends Neo4jRepository<Person,Long> {
    Optional<Person>findByUserId(Long userId);
    @Query("""
    MATCH (u:Person {userId: $userId})-[:CONNECTED_TO]-(connection:Person)
    RETURN connection
    """)
    List<Person> getFirstDegreeConnections(
            @Param("userId") Long userId
    );
}
