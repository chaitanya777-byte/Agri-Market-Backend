package com.agrimarket.agrimarket.service;


import com.agrimarket.agrimarket.dto.CartDTO;
import com.agrimarket.agrimarket.entity.Buyer;
import com.agrimarket.agrimarket.entity.Cart;
import com.agrimarket.agrimarket.entity.CartItem;
import com.agrimarket.agrimarket.entity.Product;
import com.agrimarket.agrimarket.repository.BuyerRepository;
import com.agrimarket.agrimarket.repository.CartItemRepository;
import com.agrimarket.agrimarket.repository.CartRepository;
import com.agrimarket.agrimarket.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BuyerRepository buyerRepository;

    public CartDTO getCart(Long buyerId) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseGet(() -> createCartForBuyer(buyerId));
        return new CartDTO(cart);
    }

    public CartDTO addItemToCart(Long buyerId, Long productId, BigDecimal quantity) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseGet(() -> createCartForBuyer(buyerId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStatus() != Product.ProductStatus.AVAILABLE) {
            throw new RuntimeException("Product is not available");
        }

        if (quantity.compareTo(product.getQuantity()) > 0) {
            throw new RuntimeException("Requested quantity exceeds available stock");
        }

        Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            BigDecimal newQuantity = item.getQuantity().add(quantity);

            if (newQuantity.compareTo(product.getQuantity()) > 0) {
                throw new RuntimeException("Total quantity exceeds available stock");
            }

            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            CartItem cartItem = new CartItem(cart, product, quantity);
            cartItemRepository.save(cartItem);
        }

        cart = cartRepository.findById(cart.getId()).get();
        return new CartDTO(cart);
    }

    public CartDTO updateCartItem(Long buyerId, Long itemId, BigDecimal quantity) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getBuyer().getId().equals(buyerId)) {
            throw new RuntimeException("Not authorized to update this cart item");
        }

        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            cartItemRepository.delete(item);
        } else {
            if (quantity.compareTo(item.getProduct().getQuantity()) > 0) {
                throw new RuntimeException("Requested quantity exceeds available stock");
            }
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        Cart cart = cartRepository.findByBuyerId(buyerId).get();
        return new CartDTO(cart);
    }

    public CartDTO removeCartItem(Long buyerId, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getBuyer().getId().equals(buyerId)) {
            throw new RuntimeException("Not authorized to remove this cart item");
        }

        cartItemRepository.delete(item);

        Cart cart = cartRepository.findByBuyerId(buyerId).get();
        return new CartDTO(cart);
    }

    public void clearCart(Long buyerId) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        cartItemRepository.deleteByCartId(cart.getId());
    }

    private Cart createCartForBuyer(Long buyerId) {
        Buyer buyer = buyerRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));

        Cart cart = new Cart(buyer);
        return cartRepository.save(cart);
    }
}

