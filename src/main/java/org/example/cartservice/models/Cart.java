package org.example.cartservice.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// MongoDB Document - stored in "carts" collection
// Using MongoDB (not MySQL) because cart structure is flexible:
// each user can have different numbers of items, different product types
@Document(collection = "carts")
@Getter
@Setter
public class Cart {

    @Id
    private String id; // MongoDB uses String id by default

    @Indexed(unique = true)  // one cart per userId
    private Long userId;

    private List<CartItem> items = new ArrayList<>();

    private CartState cartState;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Calculate grand total across all items
    public Double getGrandTotal() {
        return items.stream()
                .mapToDouble(CartItem::getLineTotal)
                .sum();
    }
}
