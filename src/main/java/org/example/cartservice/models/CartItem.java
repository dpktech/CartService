package org.example.cartservice.models;

import lombok.Getter;
import lombok.Setter;

// Embedded document inside Cart - not a separate MongoDB collection
// This mirrors your Product model fields from ProductCatalogService
@Getter
@Setter
public class CartItem {

    private Long productId;

    private String productTitle;

    private String imageUrl;

    private Double amount;

    private Integer quantity;

    // Total for this line item = amount * quantity
    public Double getLineTotal() {
        if (amount != null && quantity != null) {
            return amount * quantity;
        }
        return 0.0;
    }
}
