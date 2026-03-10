package org.example.cartservice.dtos;

import lombok.Getter;
import lombok.Setter;
import org.example.cartservice.models.CartItem;
import org.example.cartservice.models.CartState;

import java.util.List;

// Response DTO returned to client - mirrors your pattern in ProductCatalogService
@Getter
@Setter
public class CartResponseDto {
    private String cartId;
    private Long userId;
    private List<CartItem> items;
    private Double grandTotal;
    private CartState cartState;
    private RequestStatus requestStatus;
}
