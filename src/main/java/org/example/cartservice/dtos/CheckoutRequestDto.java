package org.example.cartservice.dtos;

import lombok.Getter;
import lombok.Setter;

// Request DTO when user clicks "Checkout"
@Getter
@Setter
public class CheckoutRequestDto {
    private Long userId;
    private String deliveryAddress;
    private String phoneNumber;
}
