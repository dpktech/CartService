package org.example.cartservice.dtos;

import lombok.Getter;
import lombok.Setter;
import org.example.cartservice.models.CartItem;

import java.util.List;

// Kafka event published to "cart-checkout" topic
// OrderManagementService consumes this to create an order
// Same pattern as EmailDto in AuthenticationService (sent via Kafka)
@Getter
@Setter
public class CheckoutEventDto {
    private Long userId;
    private String cartId;
    private List<CartItem> items;
    private Double grandTotal;
    private String deliveryAddress;
    private String phoneNumber;
}
