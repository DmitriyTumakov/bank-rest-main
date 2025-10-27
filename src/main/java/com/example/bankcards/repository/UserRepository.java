package com.example.bankcards.repository;

import com.example.bankcards.entity.UserEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends CrudRepository<UserEntity, Integer> {
    @Query(value = "SELECT * FROM Users u WHERE u.id = :id", nativeQuery = true)
    Optional<UserEntity> findById(@Param("id") Long id);

    @Query(value = "SELECT * FROM Users u WHERE u.username = :username", nativeQuery = true)
    Optional<UserEntity> findByUsername(@Param("username") String username);
}
