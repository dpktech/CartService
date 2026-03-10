package org.example.cartservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.cartservice.dtos.AddToCartRequestDto;
import org.example.cartservice.dtos.CheckoutEventDto;
import org.example.cartservice.dtos.CheckoutRequestDto;
import org.example.cartservice.models.Cart;
import org.example.cartservice.models.CartItem;
import org.example.cartservice.models.CartState;
import org.example.cartservice.producers.KafkaProducerClient;
import org.example.cartservice.repositories.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private ObjectMapper objectMapper;

    // Redis key prefix - same pattern as ProductCatalogService uses "__PRODUCTS__"
    private static final String CART_CACHE_PREFIX = "__CART__";
    private static final long CACHE_TTL_MINUTES = 30;

    // FR-3.1: Add to Cart
    public Cart addToCart(AddToCartRequestDto request) {
        // Try to find existing cart for this user in MongoDB
        Optional<Cart> existingCart = cartRepository.findByUserId(request.getUserId());

        Cart cart;
        if (existingCart.isPresent()) {
            cart = existingCart.get();
        } else {
            // Create new cart if user doesn't have one
            cart = new Cart();
            cart.setUserId(request.getUserId());
            cart.setCartState(CartState.ACTIVE);
            cart.setCreatedAt(LocalDateTime.now());
        }

        // Check if product already in cart - if yes, increase quantity
        boolean found = false;
        for (CartItem item : cart.getItems()) {
            if (item.getProductId().equals(request.getProductId())) {
                item.setQuantity(item.getQuantity() + request.getQuantity());
                found = true;
                break;
            }
        }

        // If product not in cart yet, add new item
        if (!found) {
            CartItem newItem = new CartItem();
            newItem.setProductId(request.getProductId());
            newItem.setProductTitle(request.getProductTitle());
            newItem.setImageUrl(request.getImageUrl());
            newItem.setAmount(request.getAmount());
            newItem.setQuantity(request.getQuantity());
            cart.getItems().add(newItem);
        }

        cart.setUpdatedAt(LocalDateTime.now());

        // Save to MongoDB
        Cart savedCart = cartRepository.save(cart);

        // Also cache in Redis for fast retrieval - same pattern as ProductService.getProductById()
        redisTemplate.opsForHash().put(CART_CACHE_PREFIX, request.getUserId(), savedCart);
        redisTemplate.expire(CART_CACHE_PREFIX, CACHE_TTL_MINUTES, TimeUnit.MINUTES);

        return savedCart;
    }

    // FR-3.2: Get Cart (with Redis cache check first - same pattern as ProductService)
    public Cart getCartByUserId(Long userId) {
        // Check Redis cache first
        Cart cachedCart = (Cart) redisTemplate.opsForHash().get(CART_CACHE_PREFIX, userId);
        if (cachedCart != null) {
            System.out.println("Cart FOUND IN CACHE for userId: " + userId);
            return cachedCart;
        }

        // If not in cache, fetch from MongoDB
        System.out.println("Cart NOT IN CACHE - fetching from MongoDB for userId: " + userId);
        Optional<Cart> cart = cartRepository.findByUserId(userId);
        if (cart.isPresent()) {
            // Store in Redis for next time
            redisTemplate.opsForHash().put(CART_CACHE_PREFIX, userId, cart.get());
            return cart.get();
        }

        return null;
    }

    // Remove one item from cart
    public Cart removeItemFromCart(Long userId, Long productId) {
        Optional<Cart> optionalCart = cartRepository.findByUserId(userId);
        if (optionalCart.isEmpty()) {
            throw new RuntimeException("Cart not found for userId: " + userId);
        }

        Cart cart = optionalCart.get();
        cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        cart.setUpdatedAt(LocalDateTime.now());

        Cart savedCart = cartRepository.save(cart);

        // Invalidate Redis cache
        redisTemplate.opsForHash().delete(CART_CACHE_PREFIX, userId);

        return savedCart;
    }

    // Update quantity of an item
    public Cart updateItemQuantity(Long userId, Long productId, Integer newQuantity) {
        Optional<Cart> optionalCart = cartRepository.findByUserId(userId);
        if (optionalCart.isEmpty()) {
            throw new RuntimeException("Cart not found for userId: " + userId);
        }

        Cart cart = optionalCart.get();
        for (CartItem item : cart.getItems()) {
            if (item.getProductId().equals(productId)) {
                if (newQuantity <= 0) {
                    cart.getItems().remove(item);
                } else {
                    item.setQuantity(newQuantity);
                }
                break;
            }
        }

        cart.setUpdatedAt(LocalDateTime.now());
        Cart savedCart = cartRepository.save(cart);

        // Invalidate Redis cache
        redisTemplate.opsForHash().delete(CART_CACHE_PREFIX, userId);

        return savedCart;
    }

    // FR-3.3: Checkout - publish Kafka event to OrderManagementService
    // Same pattern as AuthService.signUp() which publishes to "signup" topic
    public String checkout(CheckoutRequestDto request) {
        Optional<Cart> optionalCart = cartRepository.findByUserId(request.getUserId());
        if (optionalCart.isEmpty()) {
            throw new RuntimeException("Cart is empty for userId: " + request.getUserId());
        }

        Cart cart = optionalCart.get();
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("No items in cart to checkout.");
        }

        // Build Kafka checkout event for OrderManagementService to consume
        CheckoutEventDto checkoutEvent = new CheckoutEventDto();
        checkoutEvent.setUserId(request.getUserId());
        checkoutEvent.setCartId(cart.getId());
        checkoutEvent.setItems(cart.getItems());
        checkoutEvent.setGrandTotal(cart.getGrandTotal());
        checkoutEvent.setDeliveryAddress(request.getDeliveryAddress());
        checkoutEvent.setPhoneNumber(request.getPhoneNumber());

        try {
            // Publish to "cart-checkout" Kafka topic
            // OrderManagementService listens on this topic (same pattern as EmailService listens on "signup")
            kafkaProducerClient.sendMessage("cart-checkout",
                    objectMapper.writeValueAsString(checkoutEvent));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e.getMessage());
        }

        // Mark cart as checked out in MongoDB
        cart.setCartState(CartState.CHECKED_OUT);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        // Invalidate Redis cache
        redisTemplate.opsForHash().delete(CART_CACHE_PREFIX, request.getUserId());

        return "Checkout successful! Order is being processed.";
    }

    // Clear entire cart
    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
        redisTemplate.opsForHash().delete(CART_CACHE_PREFIX, userId);
    }
}
