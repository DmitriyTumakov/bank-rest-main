package com.example.bankcards.repository;

import com.example.bankcards.entity.CardEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends CrudRepository<CardEntity, Long> {
    @Query(value = "SELECT * FROM Cards c", nativeQuery = true)
    List<CardEntity> findAll();

    @Query(value = "SELECT * FROM Cards c WHERE c.card_number = :cardNumber", nativeQuery = true)
    Optional<CardEntity> findByCardNumber(@Param("cardNumber") String cardNumber);

    @Query(value = "SELECT * FROM Cards c WHERE c.owner_id = :ownerId", nativeQuery = true)
    List<CardEntity> findByOwnerId(@Param("ownerId") Long ownerId);
}
