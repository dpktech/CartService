package org.example.cartservice.repositories;

import org.example.cartservice.models.Cart;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends MongoRepository<Cart, String> {

    // Find cart by userId - one cart per user
    Optional<Cart> findByUserId(Long userId);

    // Check if a cart exists for a user
    boolean existsByUserId(Long userId);

    // Delete cart by userId (e.g. after checkout)
    void deleteByUserId(Long userId);
}
