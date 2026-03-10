package org.example.cartservice.controllers;

import org.example.cartservice.dtos.*;
import org.example.cartservice.models.Cart;
import org.example.cartservice.services.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    // FR-3.1: Add product to cart
    // POST /cart/add
    @PostMapping("/add")
    public ResponseEntity<CartResponseDto> addToCart(@RequestBody AddToCartRequestDto request) {
        CartResponseDto response = new CartResponseDto();
        try {
            Cart cart = cartService.addToCart(request);
            response.setCartId(cart.getId());
            response.setUserId(cart.getUserId());
            response.setItems(cart.getItems());
            response.setGrandTotal(cart.getGrandTotal());
            response.setCartState(cart.getCartState());
            response.setRequestStatus(RequestStatus.SUCCESS);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setRequestStatus(RequestStatus.FAILURE);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // FR-3.2: View cart
    // GET /cart/{userId}
    @GetMapping("/{userId}")
    public ResponseEntity<CartResponseDto> getCart(@PathVariable Long userId) {
        CartResponseDto response = new CartResponseDto();
        try {
            Cart cart = cartService.getCartByUserId(userId);
            if (cart == null) {
                response.setRequestStatus(RequestStatus.FAILURE);
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
            response.setCartId(cart.getId());
            response.setUserId(cart.getUserId());
            response.setItems(cart.getItems());
            response.setGrandTotal(cart.getGrandTotal());
            response.setCartState(cart.getCartState());
            response.setRequestStatus(RequestStatus.SUCCESS);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setRequestStatus(RequestStatus.FAILURE);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // Remove a single item from cart
    // DELETE /cart/{userId}/item/{productId}
    @DeleteMapping("/{userId}/item/{productId}")
    public ResponseEntity<CartResponseDto> removeItem(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        CartResponseDto response = new CartResponseDto();
        try {
            Cart cart = cartService.removeItemFromCart(userId, productId);
            response.setCartId(cart.getId());
            response.setUserId(cart.getUserId());
            response.setItems(cart.getItems());
            response.setGrandTotal(cart.getGrandTotal());
            response.setCartState(cart.getCartState());
            response.setRequestStatus(RequestStatus.SUCCESS);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setRequestStatus(RequestStatus.FAILURE);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // Update item quantity
    // PUT /cart/{userId}/item/{productId}?quantity=3
    @PutMapping("/{userId}/item/{productId}")
    public ResponseEntity<CartResponseDto> updateQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        CartResponseDto response = new CartResponseDto();
        try {
            Cart cart = cartService.updateItemQuantity(userId, productId, quantity);
            response.setCartId(cart.getId());
            response.setUserId(cart.getUserId());
            response.setItems(cart.getItems());
            response.setGrandTotal(cart.getGrandTotal());
            response.setCartState(cart.getCartState());
            response.setRequestStatus(RequestStatus.SUCCESS);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setRequestStatus(RequestStatus.FAILURE);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // FR-3.3: Checkout - triggers Kafka event to OrderManagementService
    // POST /cart/checkout
    @PostMapping("/checkout")
    public ResponseEntity<String> checkout(@RequestBody CheckoutRequestDto request) {
        try {
            String result = cartService.checkout(request);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // Clear entire cart
    // DELETE /cart/{userId}
    @DeleteMapping("/{userId}")
    public ResponseEntity<String> clearCart(@PathVariable Long userId) {
        try {
            cartService.clearCart(userId);
            return new ResponseEntity<>("Cart cleared successfully.", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // Exception handler - same as your RestControllerAdvisor pattern
    @ExceptionHandler({RuntimeException.class})
    public ResponseEntity<String> handleExceptions(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
