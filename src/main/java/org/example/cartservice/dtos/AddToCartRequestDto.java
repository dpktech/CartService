package org.example.cartservice.dtos;

import lombok.Getter;
import lombok.Setter;

// Request DTO to add an item to cart
// Called from frontend when user clicks "Add to Cart"
@Getter
@Setter
public class AddToCartRequestDto {
    private Long userId;
    private Long productId;
    private String productTitle;
    private String imageUrl;
    private Double amount;
    private Integer quantity;
}
